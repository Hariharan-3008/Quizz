package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.QuestionBatch;

public interface QuestionBatchRepository
        extends JpaRepository<QuestionBatch, Long> {

}