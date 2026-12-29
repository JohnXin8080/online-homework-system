package com.jxust.onlinehw.mapper;

import com.jxust.onlinehw.entity.Clazz;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 班级持久层接口
 */
@Mapper
public interface ClazzMapper {

    List<Clazz> selectList(@Param("keyword") String keyword, @Param("majorId") Long majorId);

    Clazz findById(@Param("id") Long id);

    int insert(Clazz clazz);

    int update(Clazz clazz);

    int deleteById(@Param("id") Long id);

    int countStudents(@Param("clazzId") Long clazzId);
}
