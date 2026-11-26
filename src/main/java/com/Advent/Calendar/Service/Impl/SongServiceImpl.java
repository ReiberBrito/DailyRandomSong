package com.Advent.Calendar.Service.Impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.Advent.Calendar.DTO.SongResponseDTO;
import com.Advent.Calendar.Model.Song;
import com.Advent.Calendar.Repository.SongRepository;
import com.Advent.Calendar.Service.SongService;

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
    public boolean existsByArtistAndTitle(String artist, String title) {
        return repoSong.existsByArtistAndTitle(artist, title);
    }

    @Override
    public SongResponseDTO getDailyRandomSong() {

        Song savedSong = repoSong.findByDate(LocalDate.now());

        if (savedSong != null) {
            return convertToDTO(savedSong);
        }

        List<Song> songUnPlayed = repoSong.findAllByPlayedIsFalseAndCuriosityIsNotNull();

        if (!songUnPlayed.isEmpty()) {
            Song song = songUnPlayed.get((int) (Math.random() * songUnPlayed.size()));
            song.setPlayed(true);
            song.setDate(LocalDate.now());
            repoSong.save(song);
            return convertToDTO(song);
        } else {
            return null;
        }
    }

    @Override
    public List<SongResponseDTO> getSongHistory() {
        return repoSong.findByPlayedIsTrueOrderByDateDesc().stream()
                .map(this::convertToDTO)
                .collect(java.util.stream.Collectors.toList());
    }

    private SongResponseDTO convertToDTO(Song song) {

        if (song == null) return null;

        SongResponseDTO dto = new SongResponseDTO();
        dto.setTitle(song.getTitle());
        dto.setArtist(song.getArtist());
        dto.setAlbum(song.getAlbum());
        dto.setCoverURL(song.getCoverURL());
        dto.setPreviewURL(song.getPreviewURL());
        dto.setDate(song.getDate());
        dto.setCuriosity(song.getCuriosity().getCuriosity());

        return dto;
    }
}
