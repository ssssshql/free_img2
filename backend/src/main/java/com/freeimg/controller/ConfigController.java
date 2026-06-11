package com.freeimg.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.freeimg.common.Result;
import com.freeimg.entity.SiteConfig;
import com.freeimg.mapper.SiteConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
public class ConfigController {

    private final SiteConfigMapper siteConfigMapper;

    @GetMapping
    public Result<Map<String, Object>> getConfig() {
        List<SiteConfig> configs = siteConfigMapper.selectList(null);
        Map<String, Object> map = new HashMap<>();
        for (SiteConfig c : configs) {
            map.put(c.getConfigKey(), c.getConfigValue());
        }
        int maxN = 3;
        if (map.containsKey("max_n")) {
            try { maxN = Integer.parseInt((String) map.get("max_n")); } catch (Exception ignored) {}
        }
        map.put("maxN", maxN);

        // chat config
        boolean chatEnabled = "true".equals(map.getOrDefault("chat_enabled", "true"));
        map.put("chatEnabled", chatEnabled);
        String chatModel = (String) map.getOrDefault("chat_model", "grok-4.3");
        map.put("chatModel", chatModel);

        return Result.ok(map);
    }
}
