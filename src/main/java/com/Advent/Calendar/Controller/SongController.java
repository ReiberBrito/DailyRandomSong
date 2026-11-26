package com.Advent.Calendar.Controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.Advent.Calendar.DTO.SongResponseDTO;
import com.Advent.Calendar.Model.Song;
import com.Advent.Calendar.Service.SongService;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping ("/api/songs")
public class SongController {

    private final SongService songService;

    public SongController(SongService songService) {
        this.songService = songService;
    }

    @GetMapping("/daily")
    public ResponseEntity <SongResponseDTO> getDailyRandomSong() {
        SongResponseDTO song = songService.getDailyRandomSong();
        if (song == null) {
            return ResponseEntity.notFound().build();
        } else {
            return ResponseEntity.ok(song);
        }
    }

    @GetMapping ("/history")
    public ResponseEntity <List <SongResponseDTO>> getSongByDate(){
        return ResponseEntity.ok(songService.getSongHistory());
    }
}
