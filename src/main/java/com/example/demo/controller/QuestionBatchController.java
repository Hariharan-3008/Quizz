package com.example.demo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dto.QuestionBatchRequest;
import com.example.demo.entity.QuestionBatch;
import com.example.demo.service.ExcelImportService;
import com.example.demo.service.QuestionBatchService;

@RestController
@RequestMapping("/api/batches")
public class QuestionBatchController {

	private final ExcelImportService excelImportService;
    private final QuestionBatchService service;

    public QuestionBatchController(
            QuestionBatchService service,
            ExcelImportService excelImportService) {

        this.service = service;
        this.excelImportService = excelImportService;
    }

    @PostMapping
    public QuestionBatch createBatch(
            @RequestBody QuestionBatchRequest request) {

        return service.createBatch(request);
    }

    @GetMapping
    public List<QuestionBatch> getAllBatches() {

        return service.getAllBatches();
    }
    @PostMapping("/{batchId}/upload")
    public String uploadQuestions(
            @PathVariable Long batchId,
           
            @RequestParam("file") MultipartFile file) {

        return excelImportService
                .importQuestions(batchId, file);
    }
}