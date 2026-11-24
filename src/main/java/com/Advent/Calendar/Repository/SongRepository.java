package com.Advent.Calendar.Repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Advent.Calendar.Model.Song;

public interface SongRepository extends JpaRepository<Song, Long> {

    boolean existsByArtistAndTitle(String artist, String title);

    List <Song> findAllByPlayedIsFalseAndCuriosityIsNotNull();

    Song findByDate(LocalDate date);

    List <Song> findByPlayedIsTrueOrderByDateDesc();

    Song findByArtistIgnoreCaseAndTitleContainingIgnoreCase(String artist, String title);
}
