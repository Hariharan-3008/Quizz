package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Room;

public interface RoomRepository
        extends JpaRepository<Room, Long> {
	Optional<Room> findByRoomCode(String roomCode);
	

}