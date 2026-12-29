package com.jxust.onlinehw.service;

import com.jxust.onlinehw.common.BizException;
import com.jxust.onlinehw.common.PageResult;
import com.jxust.onlinehw.common.UserContext;
import com.jxust.onlinehw.entity.User;
import com.jxust.onlinehw.mapper.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 用户管理业务
 */
@Service
public class UserService {

    private static final String DEFAULT_PASSWORD = "123456";

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public PageResult<User> page(String role, String keyword, Long clazzId, Long majorId, int page, int size) {
        int offset = Math.max(0, (page - 1) * size);
        List<User> list = userMapper.selectList(role, keyword, clazzId, majorId, offset, size);
        long total = userMapper.countList(role, keyword, clazzId, majorId);
        return PageResult.of(total, list);
    }

    public User create(User user) {
        UserContext.requireAdmin();
        if (!StringUtils.hasText(user.getUsername()) || !StringUtils.hasText(user.getRealName())) {
            throw new BizException(400, "账号和姓名不能为空");
        }
        if (userMapper.findByUsername(user.getUsername()) != null) {
            throw new BizException(400, "账号已存在");
        }
        if (!StringUtils.hasText(user.getRole())) {
            throw new BizException(400, "请选择角色");
        }
        user.setPassword(passwordEncoder.encode(StringUtils.hasText(user.getPassword()) ? user.getPassword() : DEFAULT_PASSWORD));
        user.setStatus(user.getStatus() == null ? 1 : user.getStatus());
        if (!"STUDENT".equals(user.getRole())) {
            user.setClazzId(null);
        }
        userMapper.insert(user);
        return userMapper.findById(user.getId());
    }

    public User update(Long id, User user) {
        UserContext.requireAdmin();
        User exist = userMapper.findById(id);
        if (exist == null) {
            throw new BizException(404, "用户不存在");
        }
        user.setId(id);
        if (!"STUDENT".equals(exist.getRole())) {
            user.setClazzId(null);
        }
        userMapper.update(user);
        return userMapper.findById(id);
    }

    public void delete(Long id) {
        UserContext.requireAdmin();
        if (id.equals(UserContext.id())) {
            throw new BizException(400, "不能删除当前登录账号");
        }
        User exist = userMapper.findById(id);
        if (exist == null) {
            throw new BizException(404, "用户不存在");
        }
        userMapper.deleteById(id);
    }

    public void resetPassword(Long id) {
        UserContext.requireAdmin();
        userMapper.updatePassword(id, passwordEncoder.encode(DEFAULT_PASSWORD));
    }

    public void changeStatus(Long id, Integer status) {
        UserContext.requireAdmin();
        User user = userMapper.findById(id);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }
        User patch = new User();
        patch.setId(id);
        patch.setStatus(status);
        patch.setClazzId(user.getClazzId());
        userMapper.update(patch);
    }

    public List<User> teachers() {
        return userMapper.selectList("TEACHER", null, null, null, 0, 500);
    }

    public List<User> studentsByCourse(Long courseId) {
        return userMapper.selectStudentsByCourse(courseId);
    }

    public List<User> students(Long clazzId, String keyword) {
        return userMapper.selectList("STUDENT", keyword, clazzId, null, 0, 500);
    }
}
