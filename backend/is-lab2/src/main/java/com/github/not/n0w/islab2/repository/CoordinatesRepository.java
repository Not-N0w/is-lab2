package com.github.not.n0w.islab2.repository;

import com.github.not.n0w.islab2.model.core.Coordinates;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

public interface CoordinatesRepository extends JpaRepository<Coordinates, Integer> {
}
