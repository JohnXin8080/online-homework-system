package com.jxust.onlinehw.mapper;

import com.jxust.onlinehw.entity.Assignment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 作业持久层接口
 */
@Mapper
public interface AssignmentMapper {

    List<Assignment> selectList(@Param("courseId") Long courseId,
                                @Param("teacherId") Long teacherId,
                                @Param("studentId") Long studentId,
                                @Param("status") String status,
                                @Param("keyword") String keyword,
                                @Param("offset") int offset,
                                @Param("size") int size);

    long countList(@Param("courseId") Long courseId,
                   @Param("teacherId") Long teacherId,
                   @Param("studentId") Long studentId,
                   @Param("status") String status,
                   @Param("keyword") String keyword);

    Assignment findById(@Param("id") Long id, @Param("studentId") Long studentId);

    int insert(Assignment assignment);

    int update(Assignment assignment);

    int updateStatus(@Param("id") Long id, @Param("status") String status,
                     @Param("publishTime") LocalDateTime publishTime);

    int deleteById(@Param("id") Long id);

    int countByCourse(@Param("courseId") Long courseId);

    int closeExpired(@Param("now") LocalDateTime now);
}
