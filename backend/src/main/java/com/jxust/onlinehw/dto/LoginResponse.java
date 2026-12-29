package com.jxust.onlinehw.dto;

import com.jxust.onlinehw.entity.User;

/**
 * 登录响应
 */
public class LoginResponse {

    /** JWT */
    private String token;
    /** 用户信息 */
    private User user;

    public LoginResponse() {
    }

    public LoginResponse(String token, User user) {
        this.token = token;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

}
