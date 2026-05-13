package com.parking.spaceservice.repository;

import com.parking.common.entity.ParkingSpace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SpaceRepository extends JpaRepository<ParkingSpace, Long> {
}
