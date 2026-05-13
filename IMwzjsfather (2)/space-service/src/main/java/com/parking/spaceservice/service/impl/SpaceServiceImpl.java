package com.parking.spaceservice.service.impl;

import com.parking.common.entity.ParkingSpace;
import com.parking.spaceservice.repository.SpaceRepository;
import com.parking.spaceservice.service.SpaceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SpaceServiceImpl implements SpaceService {

    @Autowired
    private SpaceRepository spaceRepository;

    @Override
    public Page<ParkingSpace> findAll(Pageable pageable) {
        return spaceRepository.findAll(pageable);
    }

    @Override
    public List<ParkingSpace> findAllList() {
        return spaceRepository.findAll();
    }

    @Override
    public ParkingSpace findById(Long id) {
        return spaceRepository.findById(id).orElse(null);
    }

    @Override
    public ParkingSpace create(ParkingSpace space) {
        return spaceRepository.save(space);
    }

    @Override
    public ParkingSpace update(Long id, ParkingSpace space) {
        ParkingSpace existing = findById(id);
        if (existing == null) {
            return null;
        }
        if (space.getSpaceNumber() != null) existing.setSpaceNumber(space.getSpaceNumber());
        if (space.getStatus() != null) existing.setStatus(space.getStatus());
        if (space.getFloor() != null) existing.setFloor(space.getFloor());
        if (space.getArea() != null) existing.setArea(space.getArea());
        return spaceRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        spaceRepository.deleteById(id);
    }

    @Override
    public ParkingSpace reserve(Long id) {
        ParkingSpace existing = findById(id);
        if (existing != null && existing.getStatus() == ParkingSpace.SpaceStatus.EMPTY) {
            existing.setStatus(ParkingSpace.SpaceStatus.OCCUPIED);
            return spaceRepository.save(existing);
        }
        return null;
    }
}
