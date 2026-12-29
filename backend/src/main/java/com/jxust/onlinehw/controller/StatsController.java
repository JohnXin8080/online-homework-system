package com.jxust.onlinehw.controller;

import com.jxust.onlinehw.common.Result;
import com.jxust.onlinehw.dto.AssignmentStatsVO;
import com.jxust.onlinehw.dto.CourseStatsVO;
import com.jxust.onlinehw.dto.OverviewVO;
import com.jxust.onlinehw.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 统计接口
 */
@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/overview")
    public Result<OverviewVO> overview() {
        return Result.ok(statsService.overview());
    }

    @GetMapping("/assignments/{id}")
    public Result<AssignmentStatsVO> assignment(@PathVariable Long id) {
        return Result.ok(statsService.assignmentStats(id));
    }

    @GetMapping("/courses/{id}")
    public Result<CourseStatsVO> course(@PathVariable Long id) {
        return Result.ok(statsService.courseStats(id));
    }
}
