package com.sakura;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class MemberController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/")
    public String listMembers(
            @RequestParam(name = "sort", required = false, defaultValue = "gen") String sort, 
            @RequestParam(name = "gen", required = false) Integer filterGen,
            Model model) {
        
        // 基本となるSQL（必要なカラムをすべて指定）
        StringBuilder sql = new StringBuilder(
        	    "SELECT member_name, generation, image_path, birth_date, zodiac, height, hometown, blood_type, is_favorite " + // ←ここにis_favoriteが必要！
        	    	    "FROM members WHERE image_path IS NOT NULL"
        	    	);
        
        // 1. 絞り込み条件（期生指定がある場合）
        if (filterGen != null) {
            sql.append(" AND generation = ").append(filterGen);
        }
        
        // 2. 並べ替え条件
        if ("height".equals(sort)) {
            // 身長順（数値に変換して降順）
            sql.append(" ORDER BY CAST(REPLACE(height, 'cm', '') AS FLOAT) DESC");
        } else if ("age".equals(sort)) {
            // 年齢順（誕生日が古い順＝年上順）
            sql.append(" ORDER BY birth_date ASC");
        } else {
            // デフォルト：期生順（2→3→4）かつ名前順
            sql.append(" ORDER BY generation ASC, member_name ASC");
        }
        
        List<Map<String, Object>> members = jdbcTemplate.queryForList(sql.toString());
        
        // 3. 各メンバーの年齢を計算してMapに追加
        LocalDate today = LocalDate.now();
        for (Map<String, Object> m : members) {
            if (m.get("birth_date") != null) {
                // DBのDate型をLocalDateに変換して年齢を算出
                java.sql.Date sqlDate = (java.sql.Date) m.get("birth_date");
                LocalDate birth = sqlDate.toLocalDate();
                int age = Period.between(birth, today).getYears();
                m.put("AGE", age);
            }
        }
        
        model.addAttribute("members", members);
        return "member_list";
    }
    
    @GetMapping("/favorite")
    public String toggleFavorite(
            @RequestParam("name") String name, 
            @RequestParam(name = "sort", defaultValue = "gen") String sort) {
        
    	// CASE文で確実に 1 と 0 を入れ替える
    	String sql = "UPDATE members SET is_favorite = CASE WHEN is_favorite = 1 THEN 0 ELSE 1 END WHERE member_name = ?";
        jdbcTemplate.update(sql, name);
        
        // ⚠️ ここが重要！ redirect:/members になっていたら、membersを消して / だけにする
        return "redirect:/?sort=" + sort;
    }
}

