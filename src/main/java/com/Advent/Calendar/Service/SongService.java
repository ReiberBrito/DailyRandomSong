package com.Advent.Calendar.Service;

import java.util.List;

import com.Advent.Calendar.Model.Song;

public interface SongService {

    Song saveSong(Song song);

    List <Song> selectAllSongs();

    Song selectSongById(Long id);

    boolean existsByArtistAndTitle(String artist, String title);

    Song getDailyRandomSong();

    List <Song> getSongHistory();
}
