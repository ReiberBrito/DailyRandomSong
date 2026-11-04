package com.Advent.Calendar.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Advent.Calendar.Model.Curiosity;

public interface CuriosityRepository extends JpaRepository<Curiosity, Long> {

}
