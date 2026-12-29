package com.jxust.onlinehw.service;

import com.jxust.onlinehw.common.BizException;
import com.jxust.onlinehw.common.PageResult;
import com.jxust.onlinehw.common.UserContext;
import com.jxust.onlinehw.dto.CourseRequest;
import com.jxust.onlinehw.entity.Course;
import com.jxust.onlinehw.entity.CourseClass;
import com.jxust.onlinehw.entity.Enrollment;
import com.jxust.onlinehw.entity.User;
import com.jxust.onlinehw.mapper.AssignmentMapper;
import com.jxust.onlinehw.mapper.CourseClassMapper;
import com.jxust.onlinehw.mapper.CourseMapper;
import com.jxust.onlinehw.mapper.EnrollmentMapper;
import com.jxust.onlinehw.mapper.SubmissionMapper;
import com.jxust.onlinehw.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 课程管理业务
 */
@Service
public class CourseService {

    private final CourseMapper courseMapper;
    private final CourseClassMapper courseClassMapper;
    private final EnrollmentMapper enrollmentMapper;
    private final UserMapper userMapper;
    private final AssignmentMapper assignmentMapper;
    private final SubmissionMapper submissionMapper;

    public CourseService(CourseMapper courseMapper, CourseClassMapper courseClassMapper,
                         EnrollmentMapper enrollmentMapper, UserMapper userMapper,
                         AssignmentMapper assignmentMapper, SubmissionMapper submissionMapper) {
        this.courseMapper = courseMapper;
        this.courseClassMapper = courseClassMapper;
        this.enrollmentMapper = enrollmentMapper;
        this.userMapper = userMapper;
        this.assignmentMapper = assignmentMapper;
        this.submissionMapper = submissionMapper;
    }

    public PageResult<Course> page(String keyword, String term, int page, int size) {
        Long teacherId = UserContext.isTeacher() ? UserContext.id() : null;
        Long studentId = UserContext.isStudent() ? UserContext.id() : null;
        int offset = Math.max(0, (page - 1) * size);
        List<Course> list = courseMapper.selectList(teacherId, studentId, keyword, term, offset, size);
        long total = courseMapper.countList(teacherId, studentId, keyword, term);
        return PageResult.of(total, list);
    }

    public Course detail(Long id) {
        Course course = courseMapper.findById(id);
        if (course == null) {
            throw new BizException(404, "课程不存在");
        }
        return course;
    }

    public List<Long> classIds(Long courseId) {
        return courseClassMapper.selectClassIds(courseId);
    }

    @Transactional
    public Course save(CourseRequest request) {
        UserContext.requireTeacherOrAdmin();
        if (!StringUtils.hasText(request.getCourseName()) || !StringUtils.hasText(request.getCourseCode())) {
            throw new BizException(400, "课程编号与课程名称不能为空");
        }
        Long teacherId = request.getTeacherId();
        if (UserContext.isTeacher()) {
            teacherId = UserContext.id();
        }
        if (teacherId == null) {
            throw new BizException(400, "请选择授课教师");
        }
        Course course = new Course();
        course.setId(request.getId());
        course.setCourseCode(request.getCourseCode());
        course.setCourseName(request.getCourseName());
        course.setCredit(request.getCredit() == null ? new java.math.BigDecimal("2.0") : request.getCredit());
        course.setHours(request.getHours() == null ? 32 : request.getHours());
        course.setTerm(StringUtils.hasText(request.getTerm()) ? request.getTerm() : "2026-2027-1");
        course.setTeacherId(teacherId);
        course.setIntro(request.getIntro());

        if (course.getId() == null) {
            courseMapper.insert(course);
        } else {
            Course exist = courseMapper.findById(course.getId());
            if (exist == null) {
                throw new BizException(404, "课程不存在");
            }
            if (UserContext.isTeacher() && !UserContext.id().equals(exist.getTeacherId())) {
                throw new BizException(403, "只能维护本人讲授的课程");
            }
            courseMapper.update(course);
        }
        syncClasses(course.getId(), request.getClassIds());
        return courseMapper.findById(course.getId());
    }

    @Transactional
    public void delete(Long id) {
        UserContext.requireTeacherOrAdmin();
        Course course = courseMapper.findById(id);
        if (course == null) {
            throw new BizException(404, "课程不存在");
        }
        if (UserContext.isTeacher() && !UserContext.id().equals(course.getTeacherId())) {
            throw new BizException(403, "只能删除本人讲授的课程");
        }
        if (assignmentMapper.countByCourse(id) > 0) {
            throw new BizException(400, "该课程下已有作业，无法删除");
        }
        courseClassMapper.deleteByCourse(id);
        enrollmentMapper.deleteByCourse(id);
        courseMapper.deleteById(id);
    }

    /**
     * 重新绑定授课班级，并同步选课记录
     */
    @Transactional
    public void syncClasses(Long courseId, List<Long> classIds) {
        List<Long> targetClassIds = classIds == null ? new ArrayList<>() : classIds;
        courseClassMapper.deleteByCourse(courseId);
        for (Long classId : targetClassIds) {
            CourseClass cc = new CourseClass();
            cc.setCourseId(courseId);
            cc.setClassId(classId);
            courseClassMapper.insert(cc);
        }

        Set<Long> targetStudents = new HashSet<>();
        for (Long classId : targetClassIds) {
            List<User> students = userMapper.selectList("STUDENT", null, classId, null, 0, 1000);
            students.forEach(s -> targetStudents.add(s.getId()));
        }
        List<Enrollment> current = enrollmentMapper.selectByCourse(courseId);
        Set<Long> currentStudents = new HashSet<>();
        for (Enrollment e : current) {
            currentStudents.add(e.getStudentId());
            if (!targetStudents.contains(e.getStudentId())
                    && submissionMapper.countByCourseAndStudent(courseId, e.getStudentId()) == 0) {
                enrollmentMapper.deleteByCourseAndStudent(courseId, e.getStudentId());
            }
        }
        for (Long studentId : targetStudents) {
            if (!currentStudents.contains(studentId)) {
                Enrollment e = new Enrollment();
                e.setCourseId(courseId);
                e.setStudentId(studentId);
                enrollmentMapper.insert(e);
            }
        }
    }

    public List<Enrollment> students(Long courseId) {
        return enrollmentMapper.selectByCourse(courseId);
    }

    public int studentCount(Long courseId) {
        return enrollmentMapper.countByCourse(courseId);
    }

    /**
     * 校验当前用户是否有权管理该课程（教师本人或管理员）
     */
    public Course requireManageable(Long courseId) {
        Course course = courseMapper.findById(courseId);
        if (course == null) {
            throw new BizException(404, "课程不存在");
        }
        if (UserContext.isTeacher() && !UserContext.id().equals(course.getTeacherId())) {
            throw new BizException(403, "只能操作本人讲授的课程");
        }
        if (UserContext.isStudent()) {
            throw new BizException(403, "学生无权执行该操作");
        }
        return course;
    }

    public boolean isEnrolled(Long courseId, Long studentId) {
        return enrollmentMapper.countByCourseAndStudent(courseId, studentId) > 0;
    }

    public List<Long> courseIdsOfStudent(Long studentId) {
        return enrollmentMapper.selectCourseIdsByStudent(studentId);
    }
}
