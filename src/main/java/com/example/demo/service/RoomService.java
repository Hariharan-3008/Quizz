package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;


import com.example.demo.dto.AnswerRequest;
import com.example.demo.dto.LeaderboardResponse;
import com.example.demo.dto.LobbyResponse;
import com.example.demo.dto.ResultResponse;
import com.example.demo.dto.RoomRequest;
import com.example.demo.dto.RoomResponse;
import com.example.demo.entity.Question;
import com.example.demo.entity.QuestionBatch;
import com.example.demo.entity.QuizAnswer;
import com.example.demo.entity.Room;
import com.example.demo.entity.RoomParticipant;
import com.example.demo.entity.User;
import com.example.demo.enums.Role;
import com.example.demo.enums.RoomStatus;
import com.example.demo.repository.QuestionBatchRepository;
import com.example.demo.repository.QuestionRepository;
import com.example.demo.repository.QuizAnswerRepository;
import com.example.demo.repository.RoomParticipantRepository;
import com.example.demo.repository.RoomRepository;


@Service
	public class RoomService {

		private final RoomParticipantRepository participantRepository;
	    private final RoomRepository roomRepository;
	    private final QuestionBatchRepository batchRepository;
	    private final QuestionRepository questionRepository;
	    private final QuizAnswerRepository answerRepository;
	    
	    

	    public RoomService(
	            RoomRepository roomRepository,
	            QuestionBatchRepository batchRepository,
	            RoomParticipantRepository participantRepository,
	            QuestionRepository questionRepository,
	            QuizAnswerRepository answerRepository) {

	        this.roomRepository = roomRepository;
	        this.batchRepository = batchRepository;
	        this.participantRepository = participantRepository;
	        this.questionRepository = questionRepository;
	        this.answerRepository = answerRepository;
	    }
	    public Room createRoom(
	            RoomRequest request,
	            User user) {

	        QuestionBatch batch =
	                batchRepository.findById(
	                        request.getBatchId())
	                        .orElseThrow();

	        if(user.getRole() != Role.ADMIN &&
	        		   user.getRole() != Role.MENTOR) {
	        		    throw new RuntimeException("Only Mentor/Admin can create rooms");
	        		}
	        Room room = new Room();

	        room.setRoomName(request.getRoomName());

	        room.setDuration(request.getDuration());

	        room.setStatus(RoomStatus.WAITING);

	        room.setQuestionBatch(batch);

	        String code = generateRoomCode();

	        System.out.println("GENERATED CODE = " + code);

	        room.setRoomCode(code);

	        room.setCreatedBy(user);
	        


	        return roomRepository.save(room);
	    }
	    private String generateRoomCode() {

	        String code;

	        do {
	            int randomCode =
	                    100000 + new java.util.Random()
	                            .nextInt(900000);

	            code = String.valueOf(randomCode);

	        } while (
	                roomRepository.findByRoomCode(code)
	                        .isPresent());

	        return code;
	    }
	    public Room startRoom(
	            String roomCode,
	            User user) {

	    	Room room =
	    	        roomRepository
	    	                .findByRoomCode(roomCode)
	    	                .orElseThrow();
	    	
	    	LocalDateTime now = LocalDateTime.now();

	    	room.setStartTime(now);

	    	room.setEndTime(
	    	        now.plusMinutes(room.getDuration()));

		        if(user.getRole() == Role.ADMIN) {

		            room.setStatus(
		                    RoomStatus.ACTIVE);

		            return roomRepository.save(room);
		        }

		        if(user.getRole() == Role.MENTOR &&
		           room.getCreatedBy()
		               .getId()
		               .equals(user.getId())) {

		            room.setStatus(
		                    RoomStatus.ACTIVE);
		            

		            return roomRepository.save(room);
		        }

		        throw new RuntimeException(
		                "You are not authorized to Active this room");
	    }
	    public Room completeRoom(
	            String roomCode,
	            User user) {

	    	Room room =
	    	        roomRepository
	    	                .findByRoomCode(roomCode)
	    	                .orElseThrow();

	        if(user.getRole() == Role.ADMIN) {

	            room.setStatus(
	                    RoomStatus.COMPLETED);

	            return roomRepository.save(room);
	        }

	        if(user.getRole() == Role.MENTOR &&
	           room.getCreatedBy()
	               .getId()
	               .equals(user.getId())) {

	            room.setStatus(
	                    RoomStatus.COMPLETED);

	            return roomRepository.save(room);
	        }

	        throw new RuntimeException(
	                "You are not authorized to complete this room");
	    }
	    public String joinRoom(
	            String roomCode,
	            User user) {

	    	System.out.println("ROOM CODE = " + roomCode);
	        System.out.println("USER = " + user.getEmail());

	        Room room = roomRepository
	                .findByRoomCode(roomCode)
	                .orElseThrow();

	        if(room.getStatus() == RoomStatus.ACTIVE) {
	            return "Quiz already started. Cannot join now.";
	        }

	        if(room.getStatus() == RoomStatus.COMPLETED) {
	            return "Quiz already completed.";
	        }

	        System.out.println("ROOM STATUS = " + room.getStatus());

	        if(room.getStatus() != RoomStatus.WAITING) {
	            return "Cannot join. Quiz already started";
	        }
	        boolean alreadyJoined =
	                participantRepository
	                        .findByRoomAndUser(
	                                room,
	                                user)
	                        .isPresent();

	        System.out.println("ALREADY JOINED = " + alreadyJoined);

	        if(alreadyJoined) {
	            return "Already Joined";
	        }

	        RoomParticipant participant =
	                new RoomParticipant();

	        participant.setRoom(room);
	        participant.setUser(user);
	        participant.setScore(0);

	        participantRepository.save(participant);

	        return "Joined Successfully";
	    }
	    public List<Question> getQuestions(
	            String roomCode) {

	    	Room room =
	    	        roomRepository
	    	                .findByRoomCode(roomCode)
	    	                .orElseThrow();

	        if(room.getStatus() != RoomStatus.ACTIVE) {
	            throw new RuntimeException(
	                "Quiz has not started yet");
	        }
	        validateRoomTimer(room);
	        return room.getQuestionBatch()
	                .getQuestions();
	    }
	    public String submitAnswer(
	            String roomCode,
	            AnswerRequest request,
	            User user) {

	    	Room room =
	    	        roomRepository.findByRoomCode(roomCode)
	    	                .orElseThrow();

	        Question question =
	                questionRepository.findById(
	                        request.getQuestionId())
	                        .orElseThrow();
	        System.out.println("================================");
	        System.out.println("DB Answer      = " + question.getCorrectAnswer());
	        System.out.println("User Answer    = " + request.getSelectedAnswer());
	        System.out.println("Equal Result   = " +
	                question.getCorrectAnswer()
	                        .equalsIgnoreCase(
	                                request.getSelectedAnswer()));
	        System.out.println("================================");
	        boolean alreadyAnswered =
	                answerRepository
	                        .findByRoomAndUserAndQuestion(
	                                room,
	                                user,
	                                question)
	                        .isPresent();
	      
	        validateRoomTimer(room);
	        if(alreadyAnswered) {
	            return "Already Answered";
	        }

	        boolean correct =
	                question.getCorrectAnswer()
	                        .equalsIgnoreCase(
	                                request.getSelectedAnswer());

	        QuizAnswer answer =
	                new QuizAnswer();

	        answer.setRoom(room);
	        answer.setUser(user);
	        answer.setQuestion(question);
	        answer.setSelectedAnswer(
	                request.getSelectedAnswer());
	        answer.setCorrect(correct);

	        answerRepository.save(answer);

	        if(correct) {

	            RoomParticipant participant =
	                    participantRepository
	                            .findByRoomAndUser(
	                                    room,
	                                    user)
	                            .orElseThrow();

	            participant.setScore(
	                    participant.getScore()
	                            + question.getMarks());

	            participantRepository.save(
	                    participant);
	        }

	        return correct
	                ? "Correct Answer"
	                : "Wrong Answer";
	    }
	    public List<LeaderboardResponse> leaderboard(
	            String roomCode) {

	    	Room room =
	    	        roomRepository
	    	                .findByRoomCode(roomCode)
	    	                .orElseThrow();

	        return participantRepository
	                .findByRoomOrderByScoreDesc(room)
	                .stream()
	                .map(p -> new LeaderboardResponse(
	                        p.getUser().getId(),
	                        p.getUser().getName(),
	                        p.getScore()))
	                .toList();
	    }
	    public String joinRoomByCode(
	            String roomCode,
	            User user) {

	        System.out.println(
	                "ROOM CODE RECEIVED = " + roomCode);

	        if(roomRepository.findByRoomCode(roomCode).isEmpty()) {
	            return "Room not found";
	        }

	        Room room = roomRepository
	                .findByRoomCode(roomCode)
	                .orElseThrow();

	        if(room.getStatus() == RoomStatus.ACTIVE) {
	            return "Quiz already started. Cannot join now.";
	        }

	        if(room.getStatus() == RoomStatus.COMPLETED) {
	            return "Quiz already completed.";
	        }

	        System.out.println(
	                "ROOM FOUND = " + room.getId());

	        return joinRoom(room.getRoomCode(), user);
	    }
	    private void validateRoomTimer(Room room) {

	        if(room.getEndTime() != null &&
	           LocalDateTime.now().isAfter(room.getEndTime())) {

	            room.setStatus(RoomStatus.COMPLETED);

	            roomRepository.save(room);

	            throw new RuntimeException(
	                    "Quiz Time Over");
	        }
	    }
	    public RoomResponse convertToResponse(Room room) {

	        RoomResponse response =
	                new RoomResponse();

	        response.setId(room.getId());
	        response.setRoomName(room.getRoomName());
	        response.setDuration(room.getDuration());
	        response.setRoomCode(room.getRoomCode());
	        response.setStatus(room.getStatus().name());

	        if(room.getCreatedBy() != null) {
	            response.setHostName(
	                    room.getCreatedBy().getName());
	        }

	        return response;
	    }
	    public LobbyResponse getLobby(
	            String roomCode){

	    	Room room =
	    	        roomRepository.findByRoomCode(roomCode)
	    	                .orElseThrow();
	    	
	        List<RoomParticipant> participants =
	                participantRepository.findByRoom(room);

	        List<String> names =
	                participants.stream()
	                        .map(p -> p.getUser().getName())
	                        .toList();

	        LobbyResponse response =
	                new LobbyResponse();

	        response.setRoomId(room.getId());
	        response.setRoomCode(room.getRoomCode());
	        response.setRoomName(room.getRoomName());
	        response.setStatus(room.getStatus().name());

	        if(room.getCreatedBy() != null) {
	            response.setHostName(
	                    room.getCreatedBy().getName());
	        }

	        response.setParticipants(names);

	        return response;
	    }
	    public List<ResultResponse> getResults(
	            String roomCode) {

	        Room room =
	                roomRepository
	                        .findByRoomCode(roomCode)
	                        .orElseThrow();

	        List<RoomParticipant> participants =
	                participantRepository
	                        .findByRoomOrderByScoreDesc(room);

	        List<ResultResponse> results =
	                new ArrayList<>();

	        int rank = 1;

	        for(RoomParticipant p : participants) {

	            results.add(
	                    new ResultResponse(
	                            rank++,
	                            p.getUser().getName(),
	                            p.getScore()));
	        }

	        return results;
	    }
	}

