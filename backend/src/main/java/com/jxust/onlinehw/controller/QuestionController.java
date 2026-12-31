package com.jxust.onlinehw.controller;

import com.jxust.onlinehw.common.PageResult;
import com.jxust.onlinehw.common.Result;
import com.jxust.onlinehw.dto.QuestionRequest;
import com.jxust.onlinehw.entity.Question;
import com.jxust.onlinehw.service.QuestionService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 题库接口
 */
@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping
    public Result<PageResult<Question>> page(@RequestParam(required = false) Long courseId,
                                             @RequestParam(required = false) String questionType,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int size) {
        return Result.ok(questionService.page(courseId, questionType, keyword, page, size));
    }

    @GetMapping("/{id}")
    public Result<Question> detail(@PathVariable Long id) {
        return Result.ok(questionService.find(id));
    }

    @PostMapping
    public Result<Question> create(@RequestBody QuestionRequest request) {
        return Result.ok(questionService.create(request));
    }

    @PutMapping("/{id}")
    public Result<Question> update(@PathVariable Long id, @RequestBody QuestionRequest request) {
        return Result.ok(questionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        questionService.delete(id);
        return Result.ok();
    }
}
