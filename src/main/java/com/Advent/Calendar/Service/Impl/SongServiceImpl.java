package com.Advent.Calendar.Service.Impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.Advent.Calendar.DTO.SongResponseDTO;
import com.Advent.Calendar.Model.Song;
import com.Advent.Calendar.Repository.SongRepository;
import com.Advent.Calendar.Service.DeezerService;
import com.Advent.Calendar.Service.SongService;

@Service
public class SongServiceImpl implements SongService {

    private final SongRepository repoSong;
    private final DeezerService deezerService;

    public SongServiceImpl(SongRepository repoSong, DeezerService deezerService) {
        this.repoSong = repoSong;
        this.deezerService = deezerService;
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

    @Override
    public String getSongPreviewURL(Long id) {
        Song song = repoSong.findById(id).orElse(null);

        if (song != null) {

            String title = song.getTitle();
            String artist = song.getArtist();
            String album = song.getAlbum();

            return deezerService.searchingPreviewUrl(artist, title, album);
        }
        return null;
    }

    private SongResponseDTO convertToDTO(Song song) {

        if (song == null)
            return null;

        SongResponseDTO dto = new SongResponseDTO();
        dto.setId(song.getId());
        dto.setTitle(song.getTitle());
        dto.setArtist(song.getArtist());
        dto.setAlbum(song.getAlbum());
        dto.setCoverURL(song.getCoverURL());
        dto.setDate(song.getDate());
        dto.setCuriosity(song.getCuriosity().getCuriosity());

        return dto;
    }
}
