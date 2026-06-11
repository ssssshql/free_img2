package com.freeimg.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.freeimg.common.Result;
import com.freeimg.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping("/{imageId}")
    public Result<Void> like(@PathVariable Long imageId) {
        favoriteService.like(StpUtil.getLoginIdAsLong(), imageId);
        return Result.ok();
    }

    @DeleteMapping("/{imageId}")
    public Result<Void> unlike(@PathVariable Long imageId) {
        favoriteService.unlike(StpUtil.getLoginIdAsLong(), imageId);
        return Result.ok();
    }

    @GetMapping("/mine")
    public Result<Map<String, Object>> myFavorites(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        return Result.ok(favoriteService.getMyFavorites(StpUtil.getLoginIdAsLong(), page, size));
    }
}
