package com.example.demo.service;

import java.io.InputStream;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.entity.Question;
import com.example.demo.entity.QuestionBatch;
import com.example.demo.repository.QuestionBatchRepository;
import com.example.demo.repository.QuestionRepository;

@Service
public class ExcelImportService {

    private final QuestionRepository questionRepository;
    private final QuestionBatchRepository batchRepository;

    public ExcelImportService(
            QuestionRepository questionRepository,
            QuestionBatchRepository batchRepository) {

        this.questionRepository = questionRepository;
        this.batchRepository = batchRepository;
    }

    public String importQuestions(
            Long batchId,
            MultipartFile file) {

        try {

            QuestionBatch batch =
                    batchRepository.findById(batchId)
                            .orElseThrow();

            InputStream inputStream =
                    file.getInputStream();

            Workbook workbook =
                    new XSSFWorkbook(inputStream);

            Sheet sheet =
                    workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                Row row = sheet.getRow(i);

                Question question =
                        new Question();

                question.setQuestionText(
                        row.getCell(0).getStringCellValue());

                question.setOptionA(
                        row.getCell(1).getStringCellValue());

                question.setOptionB(
                        row.getCell(2).getStringCellValue());

                question.setOptionC(
                        row.getCell(3).getStringCellValue());

                question.setOptionD(
                        row.getCell(4).getStringCellValue());

                question.setCorrectAnswer(
                        row.getCell(5).getStringCellValue());

                question.setMarks(
                        (int) row.getCell(6).getNumericCellValue());

                question.setQuestionBatch(batch);

                questionRepository.save(question);
            }

            workbook.close();

            return "Questions Imported Successfully";

        } catch (Exception e) {

            e.printStackTrace();

            return "Import Failed";
        }
    }
}