package com.example.demo.service;

import org.springframework.stereotype.Service;
import com.example.demo.dto.RoomRequest;
import com.example.demo.entity.QuestionBatch;
import com.example.demo.entity.Room;
import com.example.demo.entity.RoomParticipant;
import com.example.demo.entity.User;
import com.example.demo.enums.RoomStatus;
import com.example.demo.repository.QuestionBatchRepository;
import com.example.demo.repository.RoomParticipantRepository;
import com.example.demo.repository.RoomRepository;

@Service
	public class RoomService {

		private final RoomParticipantRepository participantRepository;
	    private final RoomRepository roomRepository;
	    private final QuestionBatchRepository batchRepository;

	    public RoomService(
	            RoomRepository roomRepository,
	            QuestionBatchRepository batchRepository,
	            RoomParticipantRepository participantRepository) {

	        this.roomRepository = roomRepository;
	        this.batchRepository = batchRepository;
	        this.participantRepository = participantRepository;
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
	}

