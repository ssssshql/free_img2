package com.freeimg.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.freeimg.common.Result;
import com.freeimg.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Data
    static class ProfileRequest {
        private String nickname;
        private String avatar;
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody ProfileRequest req) {
        userService.updateProfile(StpUtil.getLoginIdAsLong(), req.getNickname(), req.getAvatar());
        return Result.ok();
    }
}
