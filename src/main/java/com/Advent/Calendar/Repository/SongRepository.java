package com.Advent.Calendar.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Advent.Calendar.Model.Song;

public interface SongRepository extends JpaRepository<Song, Long> {

    boolean existsByArtistAndTitle(String artist, String title);
    
}
