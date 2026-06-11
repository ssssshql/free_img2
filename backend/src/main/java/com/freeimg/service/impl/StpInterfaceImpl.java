package com.freeimg.service.impl;

import cn.dev33.satoken.stp.StpInterface;
import com.freeimg.entity.User;
import com.freeimg.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final UserMapper userMapper;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return new ArrayList<>();
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        User user = userMapper.selectById(Long.parseLong(loginId.toString()));
        if (user == null) return new ArrayList<>();
        if ("admin".equals(user.getRole())) {
            return Collections.singletonList("admin");
        }
        return Collections.singletonList("user");
    }
}
