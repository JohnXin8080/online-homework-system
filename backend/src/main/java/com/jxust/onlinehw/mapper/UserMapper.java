package com.jxust.onlinehw.mapper;

import com.jxust.onlinehw.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户持久层接口
 */
@Mapper
public interface UserMapper {

    User findByUsername(@Param("username") String username);

    User findById(@Param("id") Long id);

    List<User> selectList(@Param("role") String role,
                          @Param("keyword") String keyword,
                          @Param("clazzId") Long clazzId,
                          @Param("majorId") Long majorId,
                          @Param("offset") int offset,
                          @Param("size") int size);

    long countList(@Param("role") String role,
                   @Param("keyword") String keyword,
                   @Param("clazzId") Long clazzId,
                   @Param("majorId") Long majorId);

    int insert(User user);

    int update(User user);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    int deleteById(@Param("id") Long id);

    long countByRole(@Param("role") String role);

    int countByClazz(@Param("clazzId") Long clazzId);

    List<User> selectStudentsByCourse(@Param("courseId") Long courseId);
}
