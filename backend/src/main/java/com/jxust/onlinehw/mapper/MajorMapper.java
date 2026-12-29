package com.jxust.onlinehw.mapper;

import com.jxust.onlinehw.entity.Major;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 专业持久层接口
 */
@Mapper
public interface MajorMapper {

    List<Major> selectList(@Param("keyword") String keyword);

    Major findById(@Param("id") Long id);

    int insert(Major major);

    int update(Major major);

    int deleteById(@Param("id") Long id);

    int countClasses(@Param("majorId") Long majorId);
}
