package com.jxust.onlinehw.service;

import com.jxust.onlinehw.common.BizException;
import com.jxust.onlinehw.common.UserContext;
import com.jxust.onlinehw.entity.Clazz;
import com.jxust.onlinehw.entity.Major;
import com.jxust.onlinehw.mapper.ClazzMapper;
import com.jxust.onlinehw.mapper.CourseClassMapper;
import com.jxust.onlinehw.mapper.MajorMapper;
import com.jxust.onlinehw.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 专业与班级管理业务
 */
@Service
public class OrgService {

    private final MajorMapper majorMapper;
    private final ClazzMapper clazzMapper;
    private final UserMapper userMapper;
    private final CourseClassMapper courseClassMapper;

    public OrgService(MajorMapper majorMapper, ClazzMapper clazzMapper,
                      UserMapper userMapper, CourseClassMapper courseClassMapper) {
        this.majorMapper = majorMapper;
        this.clazzMapper = clazzMapper;
        this.userMapper = userMapper;
        this.courseClassMapper = courseClassMapper;
    }

    public List<Major> majors(String keyword) {
        return majorMapper.selectList(keyword);
    }

    public Major saveMajor(Major major) {
        UserContext.requireAdmin();
        if (!StringUtils.hasText(major.getMajorName()) || !StringUtils.hasText(major.getMajorCode())) {
            throw new BizException(400, "专业代码与专业名称不能为空");
        }
        if (major.getId() == null) {
            majorMapper.insert(major);
        } else {
            majorMapper.update(major);
        }
        return majorMapper.findById(major.getId());
    }

    public void deleteMajor(Long id) {
        UserContext.requireAdmin();
        if (majorMapper.countClasses(id) > 0) {
            throw new BizException(400, "该专业下仍有班级，无法删除");
        }
        majorMapper.deleteById(id);
    }

    public List<Clazz> classes(String keyword, Long majorId) {
        return clazzMapper.selectList(keyword, majorId);
    }

    public Clazz saveClass(Clazz clazz) {
        UserContext.requireAdmin();
        if (!StringUtils.hasText(clazz.getClassName()) || clazz.getMajorId() == null) {
            throw new BizException(400, "班级名称与所属专业不能为空");
        }
        if (clazz.getId() == null) {
            clazzMapper.insert(clazz);
        } else {
            clazzMapper.update(clazz);
        }
        return clazzMapper.findById(clazz.getId());
    }

    public void deleteClass(Long id) {
        UserContext.requireAdmin();
        if (clazzMapper.countStudents(id) > 0) {
            throw new BizException(400, "该班级下仍有学生，无法删除");
        }
        if (courseClassMapper.countByClass(id) > 0) {
            throw new BizException(400, "该班级已被课程引用，无法删除");
        }
        clazzMapper.deleteById(id);
    }

    public Major majorOf(Long id) {
        return majorMapper.findById(id);
    }

    public int studentCountOfClass(Long clazzId) {
        return clazzMapper.countStudents(clazzId);
    }

    public int countByRole(String role) {
        return (int) userMapper.countByRole(role);
    }
}
