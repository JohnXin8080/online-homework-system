package com.jxust.onlinehw.service;

import com.jxust.onlinehw.common.BizException;
import com.jxust.onlinehw.common.LoginUser;
import com.jxust.onlinehw.common.UserContext;
import com.jxust.onlinehw.config.JwtUtil;
import com.jxust.onlinehw.dto.LoginRequest;
import com.jxust.onlinehw.dto.LoginResponse;
import com.jxust.onlinehw.entity.User;
import com.jxust.onlinehw.mapper.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 认证业务：登录、当前用户、修改密码
 */
@Service
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public LoginResponse login(LoginRequest request) {
        if (request == null || !StringUtils.hasText(request.getUsername()) || !StringUtils.hasText(request.getPassword())) {
            throw new BizException(400, "请输入账号和密码");
        }
        User user = userMapper.findByUsername(request.getUsername().trim());
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BizException(401, "账号或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(403, "账号已被停用，请联系管理员");
        }
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getRealName(), user.getRole());
        String token = jwtUtil.createToken(loginUser);
        user.setPassword(null);
        User full = userMapper.findById(user.getId());
        full.setPassword(null);
        return new LoginResponse(token, full);
    }

    public User currentUser() {
        Long id = UserContext.id();
        if (id == null) {
            throw new BizException(401, "未登录");
        }
        User user = userMapper.findById(id);
        if (user == null) {
            throw new BizException(401, "用户不存在");
        }
        user.setPassword(null);
        return user;
    }

    public void changePassword(String oldPassword, String newPassword) {
        if (!StringUtils.hasText(newPassword) || newPassword.length() < 6) {
            throw new BizException(400, "新密码长度不能少于 6 位");
        }
        User user = userMapper.findById(UserContext.id());
        User withPwd = userMapper.findByUsername(user.getUsername());
        if (!passwordEncoder.matches(oldPassword == null ? "" : oldPassword, withPwd.getPassword())) {
            throw new BizException(400, "原密码不正确");
        }
        userMapper.updatePassword(user.getId(), passwordEncoder.encode(newPassword));
    }
}
