package com.Advent.Calendar.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Advent.Calendar.Model.Curiosity;
import com.Advent.Calendar.Model.Song;

public interface CuriosityRepository extends JpaRepository<Curiosity, Long> {

    boolean existsBySong(Song song);

}
