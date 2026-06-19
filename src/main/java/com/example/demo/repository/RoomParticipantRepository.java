package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Room;
import com.example.demo.entity.RoomParticipant;
import com.example.demo.entity.User;

public interface RoomParticipantRepository
        extends JpaRepository<RoomParticipant, Long> {

    Optional<RoomParticipant> findByRoomAndUser(
            Room room,
            User user);

    List<RoomParticipant> findByRoomOrderByScoreDesc(
            Room room);

    List<RoomParticipant> findByRoom(Room room);
}