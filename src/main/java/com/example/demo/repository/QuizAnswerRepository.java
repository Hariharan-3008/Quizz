package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Question;
import com.example.demo.entity.QuizAnswer;
import com.example.demo.entity.Room;
import com.example.demo.entity.User;

public interface QuizAnswerRepository
        extends JpaRepository<QuizAnswer, Long> {

    Optional<QuizAnswer> findByRoomAndUserAndQuestion(
            Room room,
            User user,
            Question question);
}