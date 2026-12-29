package com.jxust.onlinehw.mapper;

import com.jxust.onlinehw.dto.ScoreBucket;
import com.jxust.onlinehw.entity.Submission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 作业提交持久层接口
 */
@Mapper
public interface SubmissionMapper {

    Submission findByAssignmentAndStudent(@Param("assignmentId") Long assignmentId,
                                          @Param("studentId") Long studentId);

    Submission findById(@Param("id") Long id);

    int insert(Submission submission);

    int updateContent(Submission submission);

    int updateGrade(@Param("id") Long id,
                    @Param("score") BigDecimal score,
                    @Param("comment") String comment,
                    @Param("status") String status,
                    @Param("graderId") Long graderId);

    int deleteById(@Param("id") Long id);

    List<Submission> selectByAssignment(@Param("assignmentId") Long assignmentId,
                                        @Param("status") String status);

    List<Submission> selectByStudent(@Param("studentId") Long studentId,
                                     @Param("status") String status,
                                     @Param("offset") int offset,
                                     @Param("size") int size);

    List<Submission> selectPendingByTeacher(@Param("teacherId") Long teacherId);

    long countByStudent(@Param("studentId") Long studentId, @Param("status") String status);

    long countByAssignment(@Param("assignmentId") Long assignmentId);

    long countByCourseAndStudent(@Param("courseId") Long courseId, @Param("studentId") Long studentId);

    long countGradedByAssignment(@Param("assignmentId") Long assignmentId);

    BigDecimal avgScoreByAssignment(@Param("assignmentId") Long assignmentId);

    BigDecimal avgScoreByCourse(@Param("courseId") Long courseId);

    long countPendingByTeacher(@Param("teacherId") Long teacherId);

    long countLateByAssignment(@Param("assignmentId") Long assignmentId);

    List<ScoreBucket> selectDistribution(@Param("assignmentId") Long assignmentId);
}
