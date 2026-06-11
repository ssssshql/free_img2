package com.freeimg.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.freeimg.common.UserStatus;
import com.freeimg.entity.InviteCode;
import com.freeimg.entity.User;
import com.freeimg.mapper.InviteCodeMapper;
import com.freeimg.mapper.UserMapper;
import com.freeimg.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final InviteCodeMapper inviteCodeMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void register(String username, String password, String inviteCode) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (count > 0) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("user");

        boolean useInviteCode = false;
        if (inviteCode != null && !inviteCode.isBlank()) {
            InviteCode code = inviteCodeMapper.selectOne(
                    new LambdaQueryWrapper<InviteCode>()
                            .eq(InviteCode::getCode, inviteCode)
                            .eq(InviteCode::getStatus, 0));
            if (code == null) {
                throw new RuntimeException("邀请码无效");
            }
            if (code.getUseCount() >= code.getMaxUses()) {
                throw new RuntimeException("邀请码已用完");
            }
            useInviteCode = true;
        }

        Long totalUsers = userMapper.selectCount(null);
        if (totalUsers == 0) {
            user.setRole("admin");
            user.setStatus(UserStatus.APPROVED);
        } else if (useInviteCode) {
            user.setStatus(UserStatus.APPROVED);
        } else {
            user.setStatus(UserStatus.PENDING);
        }

        userMapper.insert(user);

        if (useInviteCode) {
            InviteCode code = inviteCodeMapper.selectOne(
                    new LambdaQueryWrapper<InviteCode>()
                            .eq(InviteCode::getCode, inviteCode));
            code.setUseCount(code.getUseCount() + 1);
            if (code.getUseCount() >= code.getMaxUses()) {
                code.setStatus(1);
            }
            inviteCodeMapper.updateById(code);
        }
    }

    @Override
    public String login(String username, String password) {
        return loginWithIp(username, password, null);
    }

    @Override
    public String loginWithIp(String username, String password, String ip) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (user.getStatus() == UserStatus.PENDING) {
            throw new RuntimeException("账号正在等待管理员审批");
        }
        if (user.getStatus() == UserStatus.REJECTED) {
            throw new RuntimeException("账号已被拒绝");
        }
        if (user.getStatus() == UserStatus.BANNED) {
            throw new RuntimeException("账号已被封禁");
        }

        if (ip != null && !ip.isBlank()) {
            user.setLastLoginIp(ip);
            userMapper.updateById(user);
        }

        StpUtil.login(user.getId());
        return StpUtil.getTokenValue();
    }

    @Override
    public User getCurrentUser() {
        long userId = StpUtil.getLoginIdAsLong();
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    @Override
    public void approve(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        user.setStatus(UserStatus.APPROVED);
        userMapper.updateById(user);
    }

    @Override
    public void reject(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        user.setStatus(UserStatus.REJECTED);
        userMapper.updateById(user);
    }

    @Override
    public void ban(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        user.setStatus(UserStatus.BANNED);
        userMapper.updateById(user);
    }

    @Override
    public IPage<User> listUsers(int page, int size, Integer status) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        IPage<User> result = userMapper.selectPage(new Page<>(page, size), wrapper);
        result.getRecords().forEach(u -> u.setPassword(null));
        return result;
    }

    @Override
    public void updateProfile(Long userId, String nickname, String avatar) {
        User user = userMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        if (nickname != null) user.setNickname(nickname);
        if (avatar != null) user.setAvatar(avatar);
        userMapper.updateById(user);
    }
}
