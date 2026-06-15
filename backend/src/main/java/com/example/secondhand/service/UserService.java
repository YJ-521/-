package com.example.secondhand.service;

import com.example.secondhand.dto.LoginRequest;
import com.example.secondhand.dto.RegisterRequest;
import com.example.secondhand.entity.User;
import com.example.secondhand.mapper.UserMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    /**
     * 用户注册 — 密码明文存储
     */
    public User register(RegisterRequest request) {
        User existUser = userMapper.findByUsername(request.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword()); 
        user.setPhone(request.getPhone());

        userMapper.insert(user);
        user.setPassword(null);
        return user;
    }

   
    public User login(LoginRequest request, HttpSession session) {
        User user = userMapper.findByUsername(request.getUsername());
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }

       
        if (!request.getPassword().equals(user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        session.setAttribute("userId", user.getId());
        session.setAttribute("username", user.getUsername());

        user.setPassword(null);
        return user;
    }

    /**
     * 获取当前登录用户信息
     */
    public User getCurrentUser(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        User user = userMapper.findById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    /**
     * 退出登录
     */
    public void logout(HttpSession session) {
        session.invalidate();
    }

    /**
     * 根据ID获取用户信息
     */
    public User getUserById(Long id) {
        User user = userMapper.findById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }
}
