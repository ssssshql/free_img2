package com.freeimg.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.freeimg.entity.User;

public interface UserService {
    void register(String username, String password, String inviteCode);
    String login(String username, String password);
    User getCurrentUser();
    void approve(Long userId);
    void reject(Long userId);
    void ban(Long userId);
    String loginWithIp(String username, String password, String ip);
    IPage<User> listUsers(int page, int size, Integer status);
    void updateProfile(Long userId, String nickname, String avatar);
}
