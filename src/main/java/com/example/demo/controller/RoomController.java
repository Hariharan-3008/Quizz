package com.example.demo.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.AnswerRequest;
import com.example.demo.dto.JoinByCodeRequest;
import com.example.demo.dto.LeaderboardResponse;
import com.example.demo.dto.LobbyResponse;
import com.example.demo.dto.ResultResponse;
import com.example.demo.dto.RoomRequest;
import com.example.demo.dto.RoomResponse;
import com.example.demo.entity.Question;
import com.example.demo.entity.Room;
import com.example.demo.entity.User;
import com.example.demo.enums.Role;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.CustomUserDetails;
import com.example.demo.service.RoomService;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final UserRepository userRepository;
    private final RoomService roomService;

    public RoomController(
            RoomService roomService,
            UserRepository userRepository) {

        this.roomService = roomService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public RoomResponse createRoom(
            @RequestBody RoomRequest request) {

        String email =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow();

        if (user.getRole() != Role.MENTOR &&
                user.getRole() != Role.ADMIN) {

            throw new RuntimeException(
                    "Only Mentor/Admin can create rooms");
        }

        Room room =
                roomService.createRoom(
                        request,
                        user);

        return roomService.convertToResponse(room);
    }

    @PutMapping("/{roomCode}/start")
    public RoomResponse startRoom(
            @PathVariable String roomCode) {

        String email =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow();

        Room room =
                roomService.startRoom(
                        roomCode,
                        user);

        return roomService.convertToResponse(room);
    }

    @PutMapping("/{roomCode}/complete")
    public RoomResponse completeRoom(
            @PathVariable String roomCode) {

        String email =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow();

        Room room =
                roomService.completeRoom(
                        roomCode,
                        user);

        return roomService.convertToResponse(room);
    }

    @PostMapping("/{roomCode}/join")
    public String joinRoom(
            @PathVariable String roomCode) {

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
                roomCode,
                user);
    }

    @GetMapping("/{roomCode}/questions")
    public List<Question> getQuestions(
            @PathVariable String roomCode) {

        return roomService.getQuestions(roomCode);
    }

    @PostMapping("/{roomCode}/answer")
    public String submitAnswer(
            @PathVariable String roomCode,
            @RequestBody AnswerRequest request,
            Authentication authentication) {

        CustomUserDetails userDetails =
                (CustomUserDetails)
                        authentication.getPrincipal();

        User user =
                userRepository
                        .findByEmail(
                                userDetails.getUsername())
                        .orElseThrow();

        return roomService.submitAnswer(
                roomCode,
                request,
                user);
    }

    @GetMapping("/{roomCode}/leaderboard")
    public List<LeaderboardResponse> leaderboard(
            @PathVariable String roomCode) {

        return roomService.leaderboard(roomCode);
    }

    @PostMapping("/join-by-code")
    public String joinByCode(
            @RequestBody JoinByCodeRequest request) {

        String email =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow();

        return roomService.joinRoomByCode(
                request.getRoomCode(),
                user);
    }

    @GetMapping("/{roomCode}/lobby")
    public LobbyResponse getLobby(
            @PathVariable String roomCode) {

        return roomService.getLobby(roomCode);
    }
    @GetMapping("/{roomCode}/results")
    public List<ResultResponse> getResults(
            @PathVariable String roomCode) {

        return roomService.getResults(roomCode);
    }
}