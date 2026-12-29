package com.jxust.onlinehw.mapper;

import com.jxust.onlinehw.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 公告持久层接口
 */
@Mapper
public interface NoticeMapper {

    List<Notice> selectList(@Param("keyword") String keyword,
                            @Param("courseIds") List<Long> courseIds,
                            @Param("offset") int offset,
                            @Param("size") int size);

    long countList(@Param("keyword") String keyword, @Param("courseIds") List<Long> courseIds);

    Notice findById(@Param("id") Long id);

    int insert(Notice notice);

    int update(Notice notice);

    int deleteById(@Param("id") Long id);

    List<Notice> selectLatest(@Param("limit") int limit);
}
