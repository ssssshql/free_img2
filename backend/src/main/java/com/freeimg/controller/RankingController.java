package com.freeimg.controller;

import com.freeimg.common.Result;
import com.freeimg.service.RankingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ranking")
@RequiredArgsConstructor
public class RankingController {

    private final RankingService rankingService;

    @GetMapping
    public Result<Map<String, Object>> ranking(
            @RequestParam(defaultValue = "likes") String type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        return Result.ok(rankingService.getRanking(type, page, size));
    }
}
