package com.Advent.Calendar.Service;

import java.util.List;

import com.Advent.Calendar.DTO.SongResponseDTO;
import com.Advent.Calendar.Model.Song;

public interface SongService {

    Song saveSong(Song song);

    boolean existsByArtistAndTitle(String artist, String title);

    SongResponseDTO getDailyRandomSong();

    List <SongResponseDTO> getSongHistory();

    String getSongPreviewURL(Long id);
}
