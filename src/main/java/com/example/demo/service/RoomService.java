package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dto.AnswerRequest;
import com.example.demo.dto.LeaderboardResponse;
import com.example.demo.dto.RoomRequest;
import com.example.demo.entity.Question;
import com.example.demo.entity.QuestionBatch;
import com.example.demo.entity.QuizAnswer;
import com.example.demo.entity.Room;
import com.example.demo.entity.RoomParticipant;
import com.example.demo.entity.User;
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
	    public Room createRoom(RoomRequest request) {

	        QuestionBatch batch =
	                batchRepository.findById(
	                        request.getBatchId())
	                        .orElseThrow();

	        Room room = new Room();

	        room.setRoomName(
	                request.getRoomName());

	        room.setDuration(
	                request.getDuration());

	        room.setStatus(
	                RoomStatus.WAITING);

	        room.setQuestionBatch(batch);

	        return roomRepository.save(room);
	    }
	    public Room startRoom(Long roomId) {

	        Room room = roomRepository
	                .findById(roomId)
	                .orElseThrow();

	        room.setStatus(RoomStatus.ACTIVE);

	        return roomRepository.save(room);
	    }
	    public Room completeRoom(Long roomId) {

	        Room room = roomRepository
	                .findById(roomId)
	                .orElseThrow();

	        room.setStatus(RoomStatus.COMPLETED);

	        return roomRepository.save(room);
	    }
	    public String joinRoom(
	            Long roomId,
	            User user) {

	        System.out.println("ROOM ID = " + roomId);
	        System.out.println("USER = " + user.getEmail());

	        Room room =
	                roomRepository
	                        .findById(roomId)
	                        .orElseThrow();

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
	    public List<Question> getQuestions(Long roomId) {

	        Room room = roomRepository
	                .findById(roomId)
	                .orElseThrow();

	        return room.getQuestionBatch()
	                .getQuestions();
	    }
	    public String submitAnswer(
	            Long roomId,
	            AnswerRequest request,
	            User user) {

	        Room room =
	                roomRepository.findById(roomId)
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
	            Long roomId) {

	        Room room =
	                roomRepository
	                        .findById(roomId)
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
	}

