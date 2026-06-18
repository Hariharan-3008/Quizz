package com.example.demo.controller;

import java.util.List;


import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;

import com.example.demo.dto.AnswerRequest;
import com.example.demo.dto.LeaderboardResponse;
import com.example.demo.dto.RoomRequest;
import com.example.demo.entity.Question;
import com.example.demo.entity.Room;
import com.example.demo.entity.RoomParticipant;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.CustomUserDetails;
import com.example.demo.service.RoomService;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {
	
	private final UserRepository userRepository;
    private final RoomService roomService;

    public RoomController(RoomService roomService ,UserRepository userRepository) {
        this.roomService = roomService;
        this.userRepository=userRepository;
    }

    @PostMapping
    public Room createRoom(@RequestBody RoomRequest request) {

        System.out.println("CREATE ROOM API HIT");

        return roomService.createRoom(request);
    }
    @PutMapping("/{roomId}/start")
    public Room startRoom(
            @PathVariable Long roomId) {

        return roomService.startRoom(roomId);
    }
    @PutMapping("/{roomId}/complete")
    public Room completeRoom(
            @PathVariable Long roomId) {
        return roomService.completeRoom(roomId);
    }
    @PostMapping("/{roomId}/join")
    public String joinRoom(
            @PathVariable Long roomId) {

        String email =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow();

        return roomService.joinRoom(
                roomId,
                user);
    }
    @GetMapping("/{roomId}/questions")
    public List<Question> getQuestions(
            @PathVariable Long roomId) {

        return roomService.getQuestions(roomId);
    }
    @PostMapping("/{roomId}/answer")
    public String submitAnswer(
            @PathVariable Long roomId,
            @RequestBody AnswerRequest request,
            Authentication authentication) {

        System.out.println("SUBMIT ANSWER API HIT");
        System.out.println("Authentication = " + authentication);

        CustomUserDetails userDetails =
                (CustomUserDetails)
                        authentication.getPrincipal();

        User user =
                userRepository
                        .findByEmail(
                                userDetails.getUsername())
                        .orElseThrow();

        return roomService.submitAnswer(
                roomId,
                request,
                user);
    }
    @GetMapping("/{roomId}/leaderboard")
    public List<LeaderboardResponse> leaderboard(
            @PathVariable Long roomId) {

        return roomService.leaderboard(roomId);
    }
}