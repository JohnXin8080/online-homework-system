package com.jxust.onlinehw.controller;

import com.jxust.onlinehw.common.PageResult;
import com.jxust.onlinehw.common.Result;
import com.jxust.onlinehw.dto.CourseRequest;
import com.jxust.onlinehw.dto.CourseStatsVO;
import com.jxust.onlinehw.entity.Course;
import com.jxust.onlinehw.entity.Enrollment;
import com.jxust.onlinehw.service.CourseService;
import com.jxust.onlinehw.service.StatsService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 课程接口
 */
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;
    private final StatsService statsService;

    public CourseController(CourseService courseService, StatsService statsService) {
        this.courseService = courseService;
        this.statsService = statsService;
    }

    @GetMapping
    public Result<PageResult<Course>> page(@RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) String term,
                                           @RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        return Result.ok(courseService.page(keyword, term, page, size));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        Course course = courseService.detail(id);
        Map<String, Object> data = new HashMap<>();
        data.put("course", course);
        data.put("classIds", courseService.classIds(id));
        data.put("studentCount", courseService.studentCount(id));
        return Result.ok(data);
    }

    @PostMapping
    public Result<Course> create(@RequestBody CourseRequest request) {
        request.setId(null);
        return Result.ok(courseService.save(request));
    }

    @PutMapping("/{id}")
    public Result<Course> update(@PathVariable Long id, @RequestBody CourseRequest request) {
        request.setId(id);
        return Result.ok(courseService.save(request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return Result.ok();
    }

    @GetMapping("/{id}/students")
    public Result<List<Enrollment>> students(@PathVariable Long id) {
        courseService.requireManageable(id);
        return Result.ok(courseService.students(id));
    }

    @GetMapping("/{id}/stats")
    public Result<CourseStatsVO> stats(@PathVariable Long id) {
        return Result.ok(statsService.courseStats(id));
    }

    @PostMapping("/{id}/classes")
    public Result<Void> bindClasses(@PathVariable Long id, @RequestBody List<Long> classIds) {
        courseService.requireManageable(id);
        courseService.syncClasses(id, classIds);
        return Result.ok();
    }
}
