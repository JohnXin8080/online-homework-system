package com.jxust.onlinehw.mapper;

import com.jxust.onlinehw.entity.Question;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 题库持久层接口
 */
@Mapper
public interface QuestionMapper {

    List<Question> selectList(@Param("courseId") Long courseId,
                              @Param("teacherId") Long teacherId,
                              @Param("questionType") String questionType,
                              @Param("keyword") String keyword,
                              @Param("offset") int offset,
                              @Param("size") int size);

    long countList(@Param("courseId") Long courseId,
                   @Param("teacherId") Long teacherId,
                   @Param("questionType") String questionType,
                   @Param("keyword") String keyword);

    Question findById(@Param("id") Long id);

    int insert(Question question);

    int update(Question question);

    int deleteById(@Param("id") Long id);
}
