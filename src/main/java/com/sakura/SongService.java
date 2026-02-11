package com.sakura;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class SongService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> getAllSongsWithMembers() {
        // SQL Server用のクエリ
        // STRING_AGG を使って参加メンバーを1つの文字列にまとめます（現在はメンバー未登録でも曲が出るようにLEFT JOIN）
        String sql = "SELECT s.id, s.title, s.release_date, s.single_number, s.is_title_track, " +
                     "STRING_AGG(m.member_name, ', ') WITHIN GROUP (ORDER BY m.member_name) as member_list, " +
                     "CASE " +
                     "  WHEN s.single_number = 1 THEN N'森田 ひかる' " +
                     "  WHEN s.single_number = 2 THEN N'森田 ひかる' " +
                     "  WHEN s.single_number = 3 THEN N'田村 保乃' " +
                     "  WHEN s.single_number = 4 THEN N'山﨑 天' " +
                     "  WHEN s.single_number = 5 THEN N'守屋 麗奈' " +
                     "  WHEN s.single_number = 6 THEN N'藤吉 夏鈴' " +
                     "  WHEN s.single_number = 7 THEN N'森田 ひかる' " +
                     "  WHEN s.single_number = 8 THEN N'山﨑 天' " +
                     "  WHEN s.single_number = 9 THEN N'山下 瞳月' " +
                     "  WHEN s.single_number = 10 THEN N'山下 瞳月' " +
                     "  WHEN s.single_number = 11 THEN N'森田 ひかる' " +
                     "  WHEN s.single_number = 12 THEN N'的な 美青' " +
                     "  WHEN s.single_number = 13 THEN N'村井 優' " +
                     "  WHEN s.single_number = 14 THEN N'藤吉 夏鈴' " +
                     "  ELSE N'櫻坂46' " +
                     "END as center_name " +
                     "FROM songs s " +
                     "LEFT JOIN song_members sm ON s.id = sm.song_id " +
                     "LEFT JOIN members m ON sm.member_id = m.id " +
                     "GROUP BY s.id, s.title, s.release_date, s.single_number, s.is_title_track " +
                     "ORDER BY s.single_number ASC";
        
        return jdbcTemplate.queryForList(sql);
    }
}