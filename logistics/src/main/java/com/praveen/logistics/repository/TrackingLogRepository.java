package com.praveen.logistics.repository;

import com.praveen.logistics.entity.TrackingLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrackingLogRepository extends JpaRepository<TrackingLog, Long> {

    List<TrackingLog> findByShipmentId(Long shipmentId);
}