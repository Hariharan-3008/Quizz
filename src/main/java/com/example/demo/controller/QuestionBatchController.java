package com.example.demo.controller;

import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.QuestionBatchRequest;
import com.example.demo.entity.QuestionBatch;
import com.example.demo.service.QuestionBatchService;

@RestController
@RequestMapping("/api/batches")
public class QuestionBatchController {

    private final QuestionBatchService service;

    public QuestionBatchController(
            QuestionBatchService service) {

        this.service = service;
    }

    @PostMapping
    public QuestionBatch createBatch(
            @RequestBody QuestionBatchRequest request) {

        return service.createBatch(request);
    }
}