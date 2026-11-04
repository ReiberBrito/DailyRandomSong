package com.Advent.Calendar.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.Advent.Calendar.Model.Song;
import com.Advent.Calendar.Repository.SongRepository;

@Service
public class SongServiceImpl implements SongService {

    private final SongRepository repoSong;

    public SongServiceImpl(SongRepository repoSong) {
        this.repoSong = repoSong;
    }

    @Override
    public Song saveSong(Song song) {
        return repoSong.save(song);
    }

    @Override
    public List<Song> selectAllSongs() {
        return repoSong.findAll();
    }

    @Override
    public Song selectSongById(Long id) {
        return repoSong.findById(id).orElse(null);
    }

    @Override
    public boolean existsByArtistAndTitle(String artist, String title) {
        return repoSong.existsByArtistAndTitle(artist, title);
    }    

}
