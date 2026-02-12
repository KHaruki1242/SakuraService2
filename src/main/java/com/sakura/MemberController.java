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

@Controller
public class MemberController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/")
    public String listMembers(Model model) {
        // 画像パスがあるメンバーを、期生順(2→3→4)かつ名前順で取得するSQL
    	String sql = "SELECT member_name, generation, image_path, birth_date, zodiac, height, hometown, blood_type " +
                "FROM members " +
                "WHERE image_path IS NOT NULL " +
                "ORDER BY generation ASC, member_name ASC";
   
   List<Map<String, Object>> members = jdbcTemplate.queryForList(sql);
   model.addAttribute("members", members);
   
// Controller内で年齢を計算して追加する例
for (Map<String, Object> m : members) {
    if (m.get("BIRTH_DATE") != null) {
        java.sql.Date birthDate = (java.sql.Date) m.get("BIRTH_DATE");
        LocalDate birth = birthDate.toLocalDate();
        int age = Period.between(birth, LocalDate.now()).getYears();
        m.put("AGE", age); // AGEというキーで年齢を追加
    }
}
   return "member_list";
    }
}