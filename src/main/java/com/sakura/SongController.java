package com.sakura;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SongController {

    @Autowired
    private SongService songService;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/songs")
    public String listSongs(Model model) {
        // DBから全楽曲を取得してモデルに追加
        model.addAttribute("songs", songService.getAllSongsWithMembers());
        
        String mainSql = "SELECT " +
                "  id AS ID, " +
                "  title AS TITLE, " +
                "  single_number AS SINGLE_NUMBER, " +
                "  center_name AS CENTER_NAME, " +
                "  release_date AS RELEASE_DATE, " +
                "  mv_url AS MV_URL " +
                "FROM song_list WHERE parent_id IS NULL ORDER BY id ASC";

//全曲（カップリング含む）を取得するSQL
String allSql = "SELECT " +
               "  id AS ID, " +
               "  title AS TITLE, " +
               "  center_name AS CENTER_NAME, " +
               "  mv_url AS MV_URL, " +
               "  parent_id AS PARENT_ID " +
               "FROM song_list ORDER BY id ASC";


List<Map<String, Object>> mainSongs = jdbcTemplate.queryForList(mainSql);
List<Map<String, Object>> allSongs = jdbcTemplate.queryForList(allSql);


model.addAttribute("mainSongs", mainSongs);
model.addAttribute("allSongs", allSongs);
        return "song_list"; // これから作るhtmlファイル名
    }
    
    @GetMapping("/songs/detail")
    public String songDetail(@RequestParam("id") int songId, Model model) {
        // 楽曲情報の取得
        Map<String, Object> song = jdbcTemplate.queryForMap(
            "SELECT * FROM song_list WHERE id = ?", songId);
        
        // フォーメーション情報の取得（order_in_row で並べる）
        String sql = "SELECT f.position_row, f.is_center, m.member_name, m.image_path " +
                     "FROM song_formations f " +
                     "LEFT JOIN members m ON f.member_name = m.member_name " +
                     "WHERE f.song_id = ? " +
                     "ORDER BY f.position_row DESC, f.order_in_row ASC";
                     
        List<Map<String, Object>> formation = jdbcTemplate.queryForList(sql, songId);
        
        model.addAttribute("song", song);
        model.addAttribute("formation", formation);
        
        return "song_detail";
    }
}