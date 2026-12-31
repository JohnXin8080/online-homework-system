package com.jxust.onlinehw.service;

import com.jxust.onlinehw.common.BizException;
import com.jxust.onlinehw.common.PageResult;
import com.jxust.onlinehw.common.UserContext;
import com.jxust.onlinehw.dto.AssignmentRequest;
import com.jxust.onlinehw.entity.Assignment;
import com.jxust.onlinehw.entity.Submission;
import com.jxust.onlinehw.mapper.AssignmentMapper;
import com.jxust.onlinehw.mapper.SubmissionMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 作业发布、提交与批改业务
 */
@Service
public class AssignmentService {

    private final AssignmentMapper assignmentMapper;
    private final SubmissionMapper submissionMapper;
    private final CourseService courseService;

    public AssignmentService(AssignmentMapper assignmentMapper, SubmissionMapper submissionMapper,
                             CourseService courseService) {
        this.assignmentMapper = assignmentMapper;
        this.submissionMapper = submissionMapper;
        this.courseService = courseService;
    }

    public PageResult<Assignment> page(Long courseId, String status, String keyword, int page, int size) {
        Long teacherId = UserContext.isTeacher() ? UserContext.id() : null;
        Long studentId = UserContext.isStudent() ? UserContext.id() : null;
        int offset = Math.max(0, (page - 1) * size);
        List<Assignment> list = assignmentMapper.selectList(courseId, teacherId, studentId, status, keyword, offset, size);
        long total = assignmentMapper.countList(courseId, teacherId, studentId, status, keyword);
        return PageResult.of(total, list);
    }

    public Assignment detail(Long id) {
        Long studentId = UserContext.isStudent() ? UserContext.id() : null;
        Assignment assignment = assignmentMapper.findById(id, studentId);
        if (assignment == null) {
            throw new BizException(404, "作业不存在");
        }
        return assignment;
    }

    public Assignment create(AssignmentRequest request) {
        UserContext.requireTeacherOrAdmin();
        courseService.requireManageable(request.getCourseId());
        if (!StringUtils.hasText(request.getTitle()) || !StringUtils.hasText(request.getContent())) {
            throw new BizException(400, "作业标题与要求不能为空");
        }
        if (request.getDeadline() == null) {
            throw new BizException(400, "请选择截止时间");
        }
        Assignment assignment = new Assignment();
        assignment.setCourseId(request.getCourseId());
        assignment.setAssignmentType(normalizeType(request.getAssignmentType()));
        assignment.setTitle(request.getTitle());
        assignment.setContent(request.getContent());
        assignment.setFullScore(request.getFullScore() == null || request.getFullScore() <= 0 ? 100 : request.getFullScore());
        assignment.setDeadline(request.getDeadline());
        assignment.setAttachmentName(request.getAttachmentName());
        assignment.setAttachmentPath(request.getAttachmentPath());
        assignment.setStatus("DRAFT");
        assignment.setCreatedBy(UserContext.id());
        assignmentMapper.insert(assignment);
        return assignmentMapper.findById(assignment.getId(), null);
    }

    public Assignment update(Long id, AssignmentRequest request) {
        UserContext.requireTeacherOrAdmin();
        Assignment exist = assignmentMapper.findById(id, null);
        if (exist == null) {
            throw new BizException(404, "作业不存在");
        }
        courseService.requireManageable(exist.getCourseId());
        long submitted = submissionMapper.countByAssignment(id);
        if (submitted > 0 && request.getFullScore() != null && !request.getFullScore().equals(exist.getFullScore())) {
            throw new BizException(400, "已有学生提交，不能再修改满分值");
        }
        Assignment patch = new Assignment();
        patch.setId(id);
        patch.setAssignmentType(request.getAssignmentType() == null ? exist.getAssignmentType() : normalizeType(request.getAssignmentType()));
        patch.setTitle(StringUtils.hasText(request.getTitle()) ? request.getTitle() : exist.getTitle());
        patch.setContent(StringUtils.hasText(request.getContent()) ? request.getContent() : exist.getContent());
        patch.setFullScore(request.getFullScore() == null ? exist.getFullScore() : request.getFullScore());
        patch.setDeadline(request.getDeadline() == null ? exist.getDeadline() : request.getDeadline());
        patch.setAttachmentName(request.getAttachmentName() == null ? exist.getAttachmentName() : request.getAttachmentName());
        patch.setAttachmentPath(request.getAttachmentPath() == null ? exist.getAttachmentPath() : request.getAttachmentPath());
        assignmentMapper.update(patch);
        return assignmentMapper.findById(id, null);
    }

    public void publish(Long id) {
        UserContext.requireTeacherOrAdmin();
        Assignment exist = assignmentMapper.findById(id, null);
        if (exist == null) {
            throw new BizException(404, "作业不存在");
        }
        courseService.requireManageable(exist.getCourseId());
        if ("PUBLISHED".equals(exist.getStatus())) {
            throw new BizException(400, "作业已发布，无需重复发布");
        }
        assignmentMapper.updateStatus(id, "PUBLISHED", LocalDateTime.now());
    }

    public void close(Long id) {
        UserContext.requireTeacherOrAdmin();
        Assignment exist = assignmentMapper.findById(id, null);
        if (exist == null) {
            throw new BizException(404, "作业不存在");
        }
        courseService.requireManageable(exist.getCourseId());
        assignmentMapper.updateStatus(id, "CLOSED", null);
    }

    public void delete(Long id) {
        UserContext.requireTeacherOrAdmin();
        Assignment exist = assignmentMapper.findById(id, null);
        if (exist == null) {
            throw new BizException(404, "作业不存在");
        }
        courseService.requireManageable(exist.getCourseId());
        if (submissionMapper.countByAssignment(id) > 0) {
            throw new BizException(400, "该作业已有学生提交，无法删除");
        }
        assignmentMapper.deleteById(id);
    }

    /**
     * 学生提交作业（支持更改提交内容，已批改的不可改）
     */
    @Transactional
    public Submission submit(Long assignmentId, String content, String fileName, String filePath) {
        if (!UserContext.isStudent()) {
            throw new BizException(403, "仅学生可提交作业");
        }
        Long studentId = UserContext.id();
        Assignment assignment = assignmentMapper.findById(assignmentId, studentId);
        if (assignment == null) {
            throw new BizException(404, "作业不存在");
        }
        if ("DRAFT".equals(assignment.getStatus())) {
            throw new BizException(400, "作业尚未发布，不能提交");
        }
        if (!courseService.isEnrolled(assignment.getCourseId(), studentId)) {
            throw new BizException(403, "您未选修该课程，不能提交作业");
        }
        if (assignment.getDeadline() != null && LocalDateTime.now().isAfter(assignment.getDeadline())) {
            throw new BizException(400, "已超过截止时间，无法提交");
        }
        Submission exist = submissionMapper.findByAssignmentAndStudent(assignmentId, studentId);
        if (exist != null && "GRADED".equals(exist.getStatus())) {
            throw new BizException(400, "作业已批改，不能修改提交");
        }
        if (exist == null) {
            Submission submission = new Submission();
            submission.setAssignmentId(assignmentId);
            submission.setStudentId(studentId);
            submission.setContent(content);
            submission.setFileName(fileName);
            submission.setFilePath(filePath);
            submission.setSubmitTime(LocalDateTime.now());
            submission.setStatus("SUBMITTED");
            submissionMapper.insert(submission);
            return submissionMapper.findById(submission.getId());
        }
        exist.setContent(content);
        exist.setFileName(fileName);
        exist.setFilePath(filePath);
        exist.setSubmitTime(LocalDateTime.now());
        exist.setStatus("SUBMITTED");
        submissionMapper.updateContent(exist);
        return submissionMapper.findById(exist.getId());
    }

    public Submission mySubmission(Long assignmentId) {
        return submissionMapper.findByAssignmentAndStudent(assignmentId, UserContext.id());
    }

    public PageResult<Submission> mySubmissions(String status, int page, int size) {
        Long studentId = UserContext.id();
        int offset = Math.max(0, (page - 1) * size);
        List<Submission> list = submissionMapper.selectByStudent(studentId, status, offset, size);
        long total = submissionMapper.countByStudent(studentId, status);
        return PageResult.of(total, list);
    }

    public List<Submission> submissions(Long assignmentId, String status) {
        UserContext.requireTeacherOrAdmin();
        Assignment assignment = assignmentMapper.findById(assignmentId, null);
        if (assignment == null) {
            throw new BizException(404, "作业不存在");
        }
        courseService.requireManageable(assignment.getCourseId());
        return submissionMapper.selectByAssignment(assignmentId, status);
    }

    public List<Submission> pending() {
        UserContext.requireTeacherOrAdmin();
        return submissionMapper.selectPendingByTeacher(UserContext.id());
    }

    /**
     * 教师批改：校验得分不超过满分
     */
    public Submission grade(Long submissionId, BigDecimal score, String comment, boolean returnBack) {
        UserContext.requireTeacherOrAdmin();
        Submission submission = submissionMapper.findById(submissionId);
        if (submission == null) {
            throw new BizException(404, "提交记录不存在");
        }
        Assignment assignment = assignmentMapper.findById(submission.getAssignmentId(), null);
        courseService.requireManageable(assignment.getCourseId());
        if (score == null) {
            throw new BizException(400, "请填写得分");
        }
        if (score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(BigDecimal.valueOf(assignment.getFullScore())) > 0) {
            throw new BizException(400, "得分必须在 0 到 " + assignment.getFullScore() + " 之间");
        }
        submissionMapper.updateGrade(submissionId, score, comment, returnBack ? "RETURNED" : "GRADED", UserContext.id());
        return submissionMapper.findById(submissionId);
    }

    /**
     * 导出某次作业提交与成绩为 CSV
     */
    public String exportCsv(Long assignmentId) {
        UserContext.requireTeacherOrAdmin();
        Assignment assignment = assignmentMapper.findById(assignmentId, null);
        if (assignment == null) {
            throw new BizException(404, "作业不存在");
        }
        courseService.requireManageable(assignment.getCourseId());
        List<Submission> list = submissionMapper.selectByAssignment(assignmentId, null);
        StringBuilder sb = new StringBuilder();
        sb.append("学号,姓名,作业标题,课程,作业类型,提交时间,状态,得分,满分,评语\n");
        for (Submission s : list) {
            sb.append(csv(s.getStudentNo())).append(',')
                    .append(csv(s.getStudentName())).append(',')
                    .append(csv(assignment.getTitle())).append(',')
                    .append(csv(assignment.getCourseName())).append(',')
                    .append(typeText(assignment.getAssignmentType())).append(',')
                    .append(s.getSubmitTime() == null ? "" : s.getSubmitTime().toString().replace('T', ' ')).append(',')
                    .append(statusText(s.getStatus())).append(',')
                    .append(s.getScore() == null ? "" : s.getScore().toPlainString()).append(',')
                    .append(assignment.getFullScore()).append(',')
                    .append(csv(s.getComment())).append('\n');
        }
        return sb.toString();
    }

    /** 作业类型白名单：选择题 / 判断题 / 填空题 / 简答题 / 程序题 */
    private static final java.util.Set<String> ASSIGNMENT_TYPES =
            java.util.Set.of("CHOICE", "TRUE_FALSE", "FILL", "SHORT_ANSWER", "PROGRAM");

    /**
     * 校验并规整作业类型，未传时默认简答题
     */
    private String normalizeType(String type) {
        if (!StringUtils.hasText(type)) {
            return "SHORT_ANSWER";
        }
        String value = type.trim().toUpperCase(java.util.Locale.ROOT);
        if (!ASSIGNMENT_TYPES.contains(value)) {
            throw new BizException(400, "作业类型不合法，仅支持 CHOICE/TRUE_FALSE/FILL/SHORT_ANSWER/PROGRAM");
        }
        return value;
    }

    /**
     * 作业类型编码转中文
     */
    private String typeText(String type) {
        if (type == null) {
            return "";
        }
        return switch (type) {
            case "CHOICE" -> "选择题";
            case "TRUE_FALSE" -> "判断题";
            case "FILL" -> "填空题";
            case "PROGRAM" -> "程序题";
            default -> "简答题";
        };
    }

    private String statusText(String status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case "SUBMITTED" -> "已提交";
            case "GRADED" -> "已批改";
            case "RETURNED" -> "已退回";
            default -> status;
        };
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        String v = value.replace("\"", "\"\"");
        if (v.contains(",") || v.contains("\n")) {
            return "\"" + v + "\"";
        }
        return v;
    }
}
