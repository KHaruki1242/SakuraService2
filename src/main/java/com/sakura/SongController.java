package com.sakura;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SongController {

    @Autowired
    private SongService songService;

    @GetMapping("/songs")
    public String listSongs(Model model) {
        // DBから全楽曲を取得してモデルに追加
        model.addAttribute("songs", songService.getAllSongsWithMembers());
        return "song_list"; // これから作るhtmlファイル名
    }
}