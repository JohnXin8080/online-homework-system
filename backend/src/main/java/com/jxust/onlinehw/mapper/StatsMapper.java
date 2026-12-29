package com.jxust.onlinehw.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/**
 * 统计查询持久层接口
 */
@Mapper
public interface StatsMapper {

    long countUsers();

    long countCourses();

    long countAssignments();

    long countSubmissions();

    long countSubmissionsByTeacher(@Param("teacherId") Long teacherId);

    long countShouldSubmitTeacher(@Param("teacherId") Long teacherId);

    BigDecimal avgScoreOfStudent(@Param("studentId") Long studentId);

    long countPendingGrade(@Param("teacherId") Long teacherId);

    BigDecimal avgScore(@Param("teacherId") Long teacherId);

    long countShouldSubmit(@Param("studentId") Long studentId);

    long countSubmitted(@Param("studentId") Long studentId);
}
