package org.test.test1.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.test.test1.entity.User;
import org.test.test1.mapper.UserMapper;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    public User login(String email, String password) {
        User user = userMapper.findByEmail(email);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public boolean register(String username, String email, String password) {
        User existingUser = userMapper.findByEmail(email);
        if (existingUser != null) {
            return false;
        }
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setEmail(email);
        newUser.setPassword(password);
        return userMapper.insert(newUser) > 0;
    }

    public boolean isEmailExists(String email) {
        return userMapper.findByEmail(email) != null;
    }

    public User getUserInfo(Integer userId) {
        return userMapper.findById(userId);
    }

    public boolean updateUserInfo(User user) {
        return userMapper.update(user) > 0;
    }

    public boolean updatePassword(Integer userId, String oldPassword, String newPassword) {
        User user = userMapper.findById(userId);
        if (user == null || user.getPassword() == null) {
            return false;
        }
        if (!oldPassword.equals(user.getPassword())) {
            return false;
        }
        return userMapper.updatePassword(userId, newPassword) > 0;
    }
}