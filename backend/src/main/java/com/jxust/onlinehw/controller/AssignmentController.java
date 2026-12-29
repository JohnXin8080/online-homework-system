package com.jxust.onlinehw.controller;

import com.jxust.onlinehw.common.PageResult;
import com.jxust.onlinehw.common.Result;
import com.jxust.onlinehw.dto.AssignmentRequest;
import com.jxust.onlinehw.dto.AssignmentStatsVO;
import com.jxust.onlinehw.dto.GradeRequest;
import com.jxust.onlinehw.entity.Assignment;
import com.jxust.onlinehw.entity.Submission;
import com.jxust.onlinehw.service.AssignmentService;
import com.jxust.onlinehw.service.StatsService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 作业与批改接口
 */
@RestController
@RequestMapping("/api")
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final StatsService statsService;

    public AssignmentController(AssignmentService assignmentService, StatsService statsService) {
        this.assignmentService = assignmentService;
        this.statsService = statsService;
    }

    @GetMapping("/assignments")
    public Result<PageResult<Assignment>> page(@RequestParam(required = false) Long courseId,
                                               @RequestParam(required = false) String status,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int size) {
        return Result.ok(assignmentService.page(courseId, status, keyword, page, size));
    }

    @GetMapping("/assignments/{id}")
    public Result<Assignment> detail(@PathVariable Long id) {
        return Result.ok(assignmentService.detail(id));
    }

    @PostMapping("/assignments")
    public Result<Assignment> create(@RequestBody AssignmentRequest request) {
        return Result.ok(assignmentService.create(request));
    }

    @PutMapping("/assignments/{id}")
    public Result<Assignment> update(@PathVariable Long id, @RequestBody AssignmentRequest request) {
        return Result.ok(assignmentService.update(id, request));
    }

    @DeleteMapping("/assignments/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        assignmentService.delete(id);
        return Result.ok();
    }

    @PutMapping("/assignments/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        assignmentService.publish(id);
        return Result.ok();
    }

    @PutMapping("/assignments/{id}/close")
    public Result<Void> close(@PathVariable Long id) {
        assignmentService.close(id);
        return Result.ok();
    }

    @PostMapping("/assignments/{id}/submit")
    public Result<Submission> submit(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return Result.ok(assignmentService.submit(id, body.get("content"), body.get("fileName"), body.get("filePath")));
    }

    @GetMapping("/assignments/{id}/my-submission")
    public Result<Submission> mySubmission(@PathVariable Long id) {
        return Result.ok(assignmentService.mySubmission(id));
    }

    @GetMapping("/assignments/{id}/submissions")
    public Result<List<Submission>> submissions(@PathVariable Long id,
                                                @RequestParam(required = false) String status) {
        return Result.ok(assignmentService.submissions(id, status));
    }

    @GetMapping("/assignments/{id}/stats")
    public Result<AssignmentStatsVO> stats(@PathVariable Long id) {
        return Result.ok(statsService.assignmentStats(id));
    }

    @GetMapping("/assignments/{id}/export")
    public ResponseEntity<byte[]> export(@PathVariable Long id) {
        String csv = assignmentService.exportCsv(id);
        byte[] bytes = ("\ufeff" + csv).getBytes(StandardCharsets.UTF_8);
        String fileName = "assignment-" + id + ".csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(bytes);
    }

    @GetMapping("/submissions/pending")
    public Result<List<Submission>> pending() {
        return Result.ok(assignmentService.pending());
    }

    @GetMapping("/my/submissions")
    public Result<PageResult<Submission>> mySubmissions(@RequestParam(required = false) String status,
                                                        @RequestParam(defaultValue = "1") int page,
                                                        @RequestParam(defaultValue = "10") int size) {
        return Result.ok(assignmentService.mySubmissions(status, page, size));
    }

    @PutMapping("/submissions/{id}/grade")
    public Result<Submission> grade(@PathVariable Long id, @RequestBody GradeRequest request) {
        return Result.ok(assignmentService.grade(id, request.getScore(), request.getComment(), false));
    }

    @PutMapping("/submissions/{id}/return")
    public Result<Submission> returnBack(@PathVariable Long id, @RequestBody GradeRequest request) {
        return Result.ok(assignmentService.grade(id, request.getScore() == null
                ? java.math.BigDecimal.ZERO : request.getScore(), request.getComment(), true));
    }
}
