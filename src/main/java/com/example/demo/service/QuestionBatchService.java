package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dto.QuestionBatchRequest;
import com.example.demo.entity.QuestionBatch;
import com.example.demo.repository.QuestionBatchRepository;

@Service
public class QuestionBatchService {

    private final QuestionBatchRepository repository;

    public QuestionBatchService(
            QuestionBatchRepository repository) {

        this.repository = repository;
    }

    public QuestionBatch createBatch(
            QuestionBatchRequest request) {

        QuestionBatch batch =
                new QuestionBatch();

        batch.setBatchName(
                request.getBatchName());

        batch.setDescription(
                request.getDescription());

        return repository.save(batch);
    }

    public List<QuestionBatch> getAllBatches() {

        return repository.findAll();
    }

}