package com.freeimg.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.freeimg.common.Result;
import com.freeimg.service.ImageService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/image")
@RequiredArgsConstructor
public class ImageController {

    private final ImageService imageService;

    @Data
    static class GenerateRequest {
        private String prompt;
        private String model = "grok-imagine-image";
        private Integer n = 1;
        private String size = "auto";
        private Map<String, Object> params;
    }

    @PostMapping("/generate")
    public Result<Map<String, Object>> generate(@RequestBody GenerateRequest req) {
        long userId = StpUtil.getLoginIdAsLong();
        Long taskId = imageService.generate(userId, req.getPrompt(), req.getModel(), req.getN(), req.getSize(), req.getParams());
        return Result.ok(Map.of("taskId", taskId));
    }

    @PostMapping("/edit")
    public Result<Map<String, Object>> edit(
            @RequestParam("prompt") String prompt,
            @RequestParam(value = "model", defaultValue = "gpt-image-2") String model,
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "imageUrl", required = false) String imageUrl,
            @RequestParam(value = "n", defaultValue = "1") int n,
            @RequestParam(value = "size", defaultValue = "auto") String size) {
        long userId = StpUtil.getLoginIdAsLong();
        Long taskId;
        if (imageUrl != null && !imageUrl.isBlank()) {
            taskId = imageService.editByUrl(userId, prompt, model, imageUrl, n, size);
        } else if (image != null && !image.isEmpty()) {
            taskId = imageService.edit(userId, prompt, model, image, n, size, null);
        } else {
            return Result.fail("请上传图片或提供图片URL");
        }
        return Result.ok(Map.of("taskId", taskId));
    }

    @GetMapping("/task/{id}")
    public Result<Map<String, Object>> getTask(@PathVariable Long id) {
        return Result.ok(imageService.getTask(id));
    }

    @GetMapping("/tasks")
    public Result<Map<String, Object>> myTasks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        long userId = StpUtil.getLoginIdAsLong();
        return Result.ok(imageService.getMyTasks(userId, page, size));
    }

    @GetMapping("/mine")
    public Result<Map<String, Object>> myImages(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) Integer visibility) {
        long userId = StpUtil.getLoginIdAsLong();
        return Result.ok(imageService.getMyImages(userId, page, size, visibility));
    }

    @PutMapping("/{id}/visibility")
    public Result<Void> toggleVisibility(@PathVariable Long id) {
        imageService.toggleVisibility(id, StpUtil.getLoginIdAsLong());
        return Result.ok();
    }

    @DeleteMapping("/task/{id}")
    public Result<Void> deleteTask(@PathVariable Long id) {
        imageService.deleteTask(id, StpUtil.getLoginIdAsLong());
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        imageService.deleteImage(id, StpUtil.getLoginIdAsLong());
        return Result.ok();
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.ok(imageService.getImageDetail(id));
    }
}
