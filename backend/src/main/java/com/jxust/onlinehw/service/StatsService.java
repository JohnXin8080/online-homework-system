package com.jxust.onlinehw.service;

import com.jxust.onlinehw.common.BizException;
import com.jxust.onlinehw.common.UserContext;
import com.jxust.onlinehw.dto.AssignmentStatsVO;
import com.jxust.onlinehw.dto.CourseStatsVO;
import com.jxust.onlinehw.dto.OverviewVO;
import com.jxust.onlinehw.dto.ScoreBucket;
import com.jxust.onlinehw.entity.Assignment;
import com.jxust.onlinehw.entity.Submission;
import com.jxust.onlinehw.mapper.AssignmentMapper;
import com.jxust.onlinehw.mapper.CourseMapper;
import com.jxust.onlinehw.mapper.StatsMapper;
import com.jxust.onlinehw.mapper.SubmissionMapper;
import com.jxust.onlinehw.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 统计分析业务
 */
@Service
public class StatsService {

    private final StatsMapper statsMapper;
    private final UserMapper userMapper;
    private final CourseMapper courseMapper;
    private final AssignmentMapper assignmentMapper;
    private final SubmissionMapper submissionMapper;
    private final CourseService courseService;

    public StatsService(StatsMapper statsMapper, UserMapper userMapper, CourseMapper courseMapper,
                        AssignmentMapper assignmentMapper, SubmissionMapper submissionMapper,
                        CourseService courseService) {
        this.statsMapper = statsMapper;
        this.userMapper = userMapper;
        this.courseMapper = courseMapper;
        this.assignmentMapper = assignmentMapper;
        this.submissionMapper = submissionMapper;
        this.courseService = courseService;
    }

    public OverviewVO overview() {
        OverviewVO vo = new OverviewVO();
        if (UserContext.isStudent()) {
            Long sid = UserContext.id();
            long should = statsMapper.countShouldSubmit(sid);
            long submitted = statsMapper.countSubmitted(sid);
            vo.setCourseTotal((int) courseMapper.countList(null, sid, null, null));
            vo.setAssignmentTotal((int) should);
            vo.setSubmissionTotal((int) submitted);
            vo.setPendingGrade((int) Math.max(0, should - submitted));
            vo.setAvgScore(statsMapper.avgScoreOfStudent(sid));
            vo.setSubmitRate(rate(submitted, should));
            vo.setStudentTotal(0);
            vo.setTeacherTotal(0);
            vo.setUserTotal(0);
            return vo;
        }
        Long teacherId = UserContext.isTeacher() ? UserContext.id() : null;
        vo.setUserTotal((int) statsMapper.countUsers());
        vo.setStudentTotal((int) userMapper.countByRole("STUDENT"));
        vo.setTeacherTotal((int) userMapper.countByRole("TEACHER"));
        if (teacherId == null) {
            vo.setCourseTotal((int) statsMapper.countCourses());
            vo.setAssignmentTotal((int) statsMapper.countAssignments());
            vo.setSubmissionTotal((int) statsMapper.countSubmissions());
            vo.setPendingGrade((int) statsMapper.countPendingGrade(null));
            vo.setAvgScore(statsMapper.avgScore(null));
            long should = 0;
            List<Assignment> all = assignmentMapper.selectList(null, null, null, null, null, 0, 1000);
            for (Assignment a : all) {
                if ("DRAFT".equals(a.getStatus())) {
                    continue;
                }
                should += a.getTotalCount() == null ? 0 : a.getTotalCount();
            }
            vo.setSubmitRate(rate(statsMapper.countSubmissions(), should));
        } else {
            vo.setCourseTotal((int) courseMapper.countList(teacherId, null, null, null));
            vo.setAssignmentTotal((int) assignmentMapper.countList(null, teacherId, null, null, null));
            vo.setSubmissionTotal((int) statsMapper.countSubmissionsByTeacher(teacherId));
            vo.setPendingGrade((int) statsMapper.countPendingGrade(teacherId));
            vo.setAvgScore(statsMapper.avgScore(teacherId));
            vo.setSubmitRate(rate(statsMapper.countSubmissionsByTeacher(teacherId),
                    statsMapper.countShouldSubmitTeacher(teacherId)));
        }
        return vo;
    }

    public AssignmentStatsVO assignmentStats(Long assignmentId) {
        Assignment assignment = assignmentMapper.findById(assignmentId, null);
        if (assignment == null) {
            throw new BizException(404, "作业不存在");
        }
        if (!UserContext.isStudent()) {
            courseService.requireManageable(assignment.getCourseId());
        }
        List<Submission> submissions = submissionMapper.selectByAssignment(assignmentId, null);
        AssignmentStatsVO vo = new AssignmentStatsVO();
        vo.setAssignmentId(assignmentId);
        vo.setTitle(assignment.getTitle());
        vo.setTotalCount(assignment.getTotalCount() == null ? 0 : assignment.getTotalCount());
        vo.setSubmittedCount(submissions.size());
        long graded = submissions.stream().filter(s -> "GRADED".equals(s.getStatus())).count();
        vo.setGradedCount((int) graded);
        long late = submissions.stream()
                .filter(s -> s.getSubmitTime() != null && assignment.getDeadline() != null
                        && s.getSubmitTime().isAfter(assignment.getDeadline()))
                .count();
        vo.setLateCount((int) late);

        List<BigDecimal> scores = submissions.stream()
                .map(Submission::getScore)
                .filter(java.util.Objects::nonNull)
                .toList();
        if (!scores.isEmpty()) {
            BigDecimal sum = scores.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            vo.setAvgScore(sum.divide(BigDecimal.valueOf(scores.size()), 1, RoundingMode.HALF_UP));
            vo.setMaxScore(scores.stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO));
            vo.setMinScore(scores.stream().min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO));
            long pass = scores.stream()
                    .filter(sc -> sc.compareTo(BigDecimal.valueOf(assignment.getFullScore() * 0.6)) >= 0)
                    .count();
            vo.setPassRate(rate(pass, scores.size()));
        } else {
            vo.setAvgScore(BigDecimal.ZERO);
            vo.setMaxScore(BigDecimal.ZERO);
            vo.setMinScore(BigDecimal.ZERO);
            vo.setPassRate(BigDecimal.ZERO);
        }
        vo.setDistribution(distribution(scores, assignment.getFullScore()));
        return vo;
    }

    public CourseStatsVO courseStats(Long courseId) {
        var course = courseMapper.findById(courseId);
        if (course == null) {
            throw new BizException(404, "课程不存在");
        }
        if (!UserContext.isStudent()) {
            courseService.requireManageable(courseId);
        }
        CourseStatsVO vo = new CourseStatsVO();
        vo.setCourseId(courseId);
        vo.setCourseName(course.getCourseName());
        vo.setStudentCount(courseService.studentCount(courseId));
        List<Assignment> assignments = assignmentMapper.selectList(courseId, null, null, null, null, 0, 200);
        List<Assignment> published = assignments.stream().filter(a -> !"DRAFT".equals(a.getStatus())).toList();
        vo.setAssignmentCount(published.size());
        long should = published.stream().mapToLong(a -> a.getTotalCount() == null ? 0 : a.getTotalCount()).sum();
        long submitted = published.stream().mapToLong(a -> a.getSubmittedCount() == null ? 0 : a.getSubmittedCount()).sum();
        vo.setSubmitRate(rate(submitted, should));
        vo.setAvgScore(submissionMapper.avgScoreByCourse(courseId) == null
                ? BigDecimal.ZERO : submissionMapper.avgScoreByCourse(courseId));
        return vo;
    }

    private List<ScoreBucket> distribution(List<BigDecimal> scores, int fullScore) {
        String[] ranges = {"90-100", "80-89", "70-79", "60-69", "60以下"};
        int[] counts = new int[ranges.length];
        for (BigDecimal score : scores) {
            double ratio = fullScore == 0 ? 0 : score.doubleValue() / fullScore * 100;
            if (ratio >= 90) {
                counts[0]++;
            } else if (ratio >= 80) {
                counts[1]++;
            } else if (ratio >= 70) {
                counts[2]++;
            } else if (ratio >= 60) {
                counts[3]++;
            } else {
                counts[4]++;
            }
        }
        List<ScoreBucket> list = new ArrayList<>();
        for (int i = 0; i < ranges.length; i++) {
            ScoreBucket bucket = new ScoreBucket();
            bucket.setRange(ranges[i]);
            bucket.setCount(counts[i]);
            list.add(bucket);
        }
        return list;
    }

    private BigDecimal rate(long part, long total) {
        if (total <= 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(part * 100.0 / total).setScale(1, RoundingMode.HALF_UP);
    }
}
