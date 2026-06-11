package com.freeimg.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.freeimg.common.Result;
import com.freeimg.entity.InviteCode;
import com.freeimg.entity.PromptTemplate;
import com.freeimg.entity.SiteConfig;
import com.freeimg.mapper.SiteConfigMapper;
import com.freeimg.service.AdminService;
import com.freeimg.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@SaCheckRole("admin")
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;
    private final SiteConfigMapper siteConfigMapper;

    @GetMapping("/users")
    public Result<?> listUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        return Result.ok(userService.listUsers(page, size, status));
    }

    @PutMapping("/users/{id}/approve")
    public Result<Void> approve(@PathVariable Long id) {
        userService.approve(id);
        return Result.ok();
    }

    @PutMapping("/users/{id}/reject")
    public Result<Void> reject(@PathVariable Long id) {
        userService.reject(id);
        return Result.ok();
    }

    @PutMapping("/users/{id}/ban")
    public Result<Void> ban(@PathVariable Long id) {
        userService.ban(id);
        return Result.ok();
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.ok(adminService.getStats());
    }

    @Data
    static class InviteCodeRequest {
        private int maxUses = 1;
    }

    @PostMapping("/invite-code")
    public Result<Map<String, String>> createInviteCode(@RequestBody InviteCodeRequest req) {
        String code = adminService.generateInviteCode(StpUtil.getLoginIdAsLong(), req.getMaxUses());
        return Result.ok(Map.of("code", code));
    }

    @GetMapping("/invite-codes")
    public Result<?> listInviteCodes(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(adminService.listInviteCodes(page, size));
    }

    @DeleteMapping("/invite-code/{id}")
    public Result<Void> disableInviteCode(@PathVariable Long id) {
        adminService.disableInviteCode(id);
        return Result.ok();
    }

    @GetMapping("/prompt-templates")
    public Result<?> listPromptTemplates(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) String category) {
        return Result.ok(adminService.listPromptTemplates(page, size, category));
    }

    @PostMapping("/prompt-template")
    public Result<Void> createTemplate(@RequestBody PromptTemplate template) {
        adminService.createPromptTemplate(template);
        return Result.ok();
    }

    @PutMapping("/prompt-template/{id}")
    public Result<Void> updateTemplate(@PathVariable Long id, @RequestBody PromptTemplate template) {
        template.setId(id);
        adminService.updatePromptTemplate(template);
        return Result.ok();
    }

    @DeleteMapping("/prompt-template/{id}")
    public Result<Void> deleteTemplate(@PathVariable Long id) {
        adminService.deletePromptTemplate(id);
        return Result.ok();
    }

    @GetMapping("/configs")
    public Result<?> listConfigs() {
        return Result.ok(siteConfigMapper.selectList(null));
    }

    @Data
    static class ConfigUpdateRequest {
        private String configValue;
    }

    @PutMapping("/config/{key}")
    public Result<Void> updateConfig(@PathVariable String key, @RequestBody ConfigUpdateRequest req) {
        SiteConfig config = siteConfigMapper.selectOne(
                new LambdaQueryWrapper<SiteConfig>().eq(SiteConfig::getConfigKey, key));
        if (config == null) {
            config = new SiteConfig();
            config.setConfigKey(key);
            config.setConfigValue(req.getConfigValue());
            siteConfigMapper.insert(config);
        } else {
            config.setConfigValue(req.getConfigValue());
            siteConfigMapper.updateById(config);
        }
        return Result.ok();
    }
}
