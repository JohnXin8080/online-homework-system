package com.jxust.onlinehw.service;

import com.jxust.onlinehw.common.BizException;
import com.jxust.onlinehw.common.PageResult;
import com.jxust.onlinehw.common.UserContext;
import com.jxust.onlinehw.entity.Course;
import com.jxust.onlinehw.entity.Notice;
import com.jxust.onlinehw.mapper.CourseMapper;
import com.jxust.onlinehw.mapper.NoticeMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 公告业务，按角色控制可见范围
 */
@Service
public class NoticeService {

    private final NoticeMapper noticeMapper;
    private final CourseMapper courseMapper;
    private final CourseService courseService;

    public NoticeService(NoticeMapper noticeMapper, CourseMapper courseMapper, CourseService courseService) {
        this.noticeMapper = noticeMapper;
        this.courseMapper = courseMapper;
        this.courseService = courseService;
    }

    public PageResult<Notice> page(String keyword, int page, int size) {
        List<Long> courseIds = visibleCourseIds();
        int offset = Math.max(0, (page - 1) * size);
        List<Notice> list = noticeMapper.selectList(keyword, courseIds, offset, size);
        long total = noticeMapper.countList(keyword, courseIds);
        return PageResult.of(total, list);
    }

    public List<Notice> latest(int limit) {
        return noticeMapper.selectLatest(limit);
    }

    private List<Long> visibleCourseIds() {
        if (UserContext.isAdmin()) {
            return null;
        }
        if (UserContext.isStudent()) {
            return courseService.courseIdsOfStudent(UserContext.id());
        }
        List<Course> courses = courseMapper.selectList(UserContext.id(), null, null, null, 0, 200);
        List<Long> ids = new ArrayList<>();
        courses.forEach(c -> ids.add(c.getId()));
        return ids;
    }

    public Notice save(Notice notice) {
        UserContext.requireTeacherOrAdmin();
        if (!StringUtils.hasText(notice.getTitle()) || !StringUtils.hasText(notice.getContent())) {
            throw new BizException(400, "公告标题与内容不能为空");
        }
        if (UserContext.isTeacher() && notice.getCourseId() != null) {
            courseService.requireManageable(notice.getCourseId());
        }
        notice.setPublisherId(UserContext.id());
        notice.setTop(notice.getTop() == null ? 0 : notice.getTop());
        if (notice.getId() == null) {
            noticeMapper.insert(notice);
        } else {
            noticeMapper.update(notice);
        }
        return noticeMapper.findById(notice.getId());
    }

    public void delete(Long id) {
        UserContext.requireTeacherOrAdmin();
        Notice notice = noticeMapper.findById(id);
        if (notice == null) {
            throw new BizException(404, "公告不存在");
        }
        if (UserContext.isTeacher() && !UserContext.id().equals(notice.getPublisherId())) {
            throw new BizException(403, "只能删除本人发布的公告");
        }
        noticeMapper.deleteById(id);
    }
}
