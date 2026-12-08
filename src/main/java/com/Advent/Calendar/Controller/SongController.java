package com.Advent.Calendar.Controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.Advent.Calendar.DTO.SongResponseDTO;
import com.Advent.Calendar.Service.SongService;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping ("/api/songs")
@CrossOrigin (origins = "*")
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

    @GetMapping ("/{id}/preview")
    public ResponseEntity <Map <String, String> > getSongPreview(@PathVariable Long id) {
        String previewURL = songService.getSongPreviewURL(id);
        
        if (previewURL != null) {
            return ResponseEntity.ok(Map.of("previewURL", previewURL));
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}