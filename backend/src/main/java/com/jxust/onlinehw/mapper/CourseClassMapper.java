package com.jxust.onlinehw.mapper;

import com.jxust.onlinehw.entity.CourseClass;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 课程-班级关联持久层接口
 */
@Mapper
public interface CourseClassMapper {

    int insert(CourseClass courseClass);

    int deleteByCourse(@Param("courseId") Long courseId);

    List<Long> selectClassIds(@Param("courseId") Long courseId);

    int countByClass(@Param("classId") Long classId);
}
