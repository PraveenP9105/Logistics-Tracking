package com.praveen.logistics.repository;

import com.praveen.logistics.entity.Route;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RouteRepository extends JpaRepository<Route, Long> {
}