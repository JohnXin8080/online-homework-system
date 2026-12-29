package com.jxust.onlinehw.mapper;

import com.jxust.onlinehw.entity.Enrollment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 选课持久层接口
 */
@Mapper
public interface EnrollmentMapper {

    int insert(Enrollment enrollment);

    int deleteByCourse(@Param("courseId") Long courseId);

    int deleteByCourseAndStudent(@Param("courseId") Long courseId, @Param("studentId") Long studentId);

    int countByCourseAndStudent(@Param("courseId") Long courseId, @Param("studentId") Long studentId);

    int countByCourse(@Param("courseId") Long courseId);

    List<Enrollment> selectByCourse(@Param("courseId") Long courseId);

    List<Long> selectCourseIdsByStudent(@Param("studentId") Long studentId);
}
