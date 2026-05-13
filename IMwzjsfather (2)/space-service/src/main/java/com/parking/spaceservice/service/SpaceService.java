package com.parking.spaceservice.service;

import com.parking.common.entity.ParkingSpace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface SpaceService {
    Page<ParkingSpace> findAll(Pageable pageable);
    ParkingSpace findById(Long id);
    ParkingSpace create(ParkingSpace space);
    ParkingSpace update(Long id, ParkingSpace space);
    void delete(Long id);
    ParkingSpace reserve(Long id);
    List<ParkingSpace> findAllList();
}
