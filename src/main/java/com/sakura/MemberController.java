package com.sakura;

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
        String sql = "SELECT member_name, generation, image_path " +
                     "FROM members " +
                     "WHERE image_path IS NOT NULL " +
                     "ORDER BY generation ASC, member_name ASC";
        
        List<Map<String, Object>> members = jdbcTemplate.queryForList(sql);
        
        // 取得したリストを "members" という名前でHTMLに渡す
        model.addAttribute("members", members);
        
        return "member_list"; // member_list.htmlを呼び出す
    }
}