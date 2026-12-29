package com.jxust.onlinehw.mapper;

import com.jxust.onlinehw.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 课程持久层接口
 */
@Mapper
public interface CourseMapper {

    List<Course> selectList(@Param("teacherId") Long teacherId,
                            @Param("studentId") Long studentId,
                            @Param("keyword") String keyword,
                            @Param("term") String term,
                            @Param("offset") int offset,
                            @Param("size") int size);

    long countList(@Param("teacherId") Long teacherId,
                   @Param("studentId") Long studentId,
                   @Param("keyword") String keyword,
                   @Param("term") String term);

    Course findById(@Param("id") Long id);

    int insert(Course course);

    int update(Course course);

    int deleteById(@Param("id") Long id);

    int countAssignments(@Param("courseId") Long courseId);
}
