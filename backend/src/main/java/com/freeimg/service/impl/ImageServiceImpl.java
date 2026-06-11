package com.freeimg.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.freeimg.common.ImageVisibility;
import com.freeimg.entity.GenerationTask;
import com.freeimg.entity.ImageRecord;
import com.freeimg.mapper.DailyUsageMapper;
import com.freeimg.mapper.GenerationTaskMapper;
import com.freeimg.mapper.ImageRecordMapper;
import com.freeimg.service.ImageService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImageServiceImpl implements ImageService {

    private final GenerationTaskMapper taskMapper;
    private final ImageRecordMapper imageRecordMapper;
    private final DailyUsageMapper dailyUsageMapper;
    private final ObjectMapper objectMapper;
    private final ImageTaskWorker imageTaskWorker;

    @Value("${freeimg.daily-limit:20}")
    private int dailyLimit;

    @Override
    public Long generate(Long userId, String prompt, String model, int n, String size, Map<String, Object> params) {
        checkDailyLimit(userId);

        GenerationTask task = new GenerationTask();
        task.setUserId(userId);
        task.setPrompt(prompt);
        task.setModel(model);
        task.setN(n);
        task.setSize(size);
        task.setType(0);
        task.setStatus(0);
        if (params != null) {
            try { task.setExtParams(objectMapper.writeValueAsString(params)); } catch (Exception ignored) {}
        }
        taskMapper.insert(task);

        imageTaskWorker.processGeneration(task.getId(), prompt, model, n, size);
        return task.getId();
    }

    @Override
    public Long edit(Long userId, String prompt, String model, MultipartFile image, int n, String size, Map<String, Object> params) {
        checkDailyLimit(userId);

        GenerationTask task = new GenerationTask();
        task.setUserId(userId);
        task.setPrompt(prompt);
        task.setModel(model != null ? model : "gpt-image-2");
        task.setN(n);
        task.setSize(size);
        task.setType(1);
        task.setStatus(0);
        if (params != null) {
            try { task.setExtParams(objectMapper.writeValueAsString(params)); } catch (Exception ignored) {}
        }
        taskMapper.insert(task);

        try {
            byte[] imageData = image.getBytes();
            String filename = image.getOriginalFilename();
            imageTaskWorker.processEdit(task.getId(), prompt, task.getModel(), n, size, imageData, filename);
        } catch (Exception e) {
            throw new RuntimeException("读取上传文件失败", e);
        }
        return task.getId();
    }

    @Override
    public Long editByUrl(Long userId, String prompt, String model, String imageUrl, int n, String size) {
        checkDailyLimit(userId);

        GenerationTask task = new GenerationTask();
        task.setUserId(userId);
        task.setPrompt(prompt);
        task.setModel(model != null ? model : "gpt-image-2");
        task.setN(n);
        task.setSize(size);
        task.setType(1);
        task.setStatus(0);
        taskMapper.insert(task);

        imageTaskWorker.processEditByUrl(task.getId(), prompt, task.getModel(), n, size, imageUrl);
        return task.getId();
    }

    @Override
    public Map<String, Object> getTask(Long taskId) {
        GenerationTask task = taskMapper.selectById(taskId);
        Map<String, Object> result = new HashMap<>();
        result.put("id", task.getId());
        result.put("status", task.getStatus());
        result.put("errorMessage", task.getErrorMessage());
        result.put("n", task.getN());
        result.put("size", task.getSize());

        if (task.getImageUrls() != null) {
            try {
                List<String> urls = objectMapper.readValue(task.getImageUrls(), new TypeReference<List<String>>() {});
                result.put("imageUrls", urls);
            } catch (Exception e) {
                log.error("解析imageUrls失败", e);
            }
        }

        if (task.getImageRecordId() != null) {
            ImageRecord record = imageRecordMapper.selectById(task.getImageRecordId());
            if (record != null) {
                result.put("imageUrl", record.getImageUrl());
                result.put("prompt", record.getPrompt());
            }
        }
        return result;
    }

    @Override
    public Map<String, Object> getMyTasks(Long userId, int page, int size) {
        LambdaQueryWrapper<GenerationTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GenerationTask::getUserId, userId);
        wrapper.in(GenerationTask::getStatus, 2, 3);
        wrapper.orderByDesc(GenerationTask::getCreatedAt);
        IPage<GenerationTask> result = taskMapper.selectPage(new Page<>(page, size), wrapper);

        java.util.List<java.util.Map<String, Object>> records = new java.util.ArrayList<>();
        for (GenerationTask task : result.getRecords()) {
            java.util.Map<String, Object> map = new java.util.HashMap<>();
            map.put("taskId", task.getId());
            map.put("prompt", task.getPrompt());
            map.put("status", task.getStatus());
            map.put("n", task.getN());
            map.put("size", task.getSize());
            map.put("errorMessage", task.getErrorMessage());
            map.put("createdAt", task.getCreatedAt());

            if (task.getImageUrls() != null) {
                try {
                    List<String> urls = objectMapper.readValue(task.getImageUrls(), new TypeReference<List<String>>() {});
                    map.put("imageUrls", urls);
                    if (!urls.isEmpty()) map.put("imageUrl", urls.get(0));
                } catch (Exception ignored) {}
            } else if (task.getImageRecordId() != null) {
                ImageRecord record = imageRecordMapper.selectById(task.getImageRecordId());
                if (record != null) map.put("imageUrl", record.getImageUrl());
            }
            records.add(map);
        }

        Map<String, Object> map = new HashMap<>();
        map.put("records", records);
        map.put("total", result.getTotal());
        return map;
    }

    @Override
    public Map<String, Object> getMyImages(Long userId, int page, int size, Integer visibility) {
        LambdaQueryWrapper<ImageRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ImageRecord::getUserId, userId);
        if (visibility != null) {
            wrapper.eq(ImageRecord::getVisibility, visibility);
        }
        wrapper.orderByDesc(ImageRecord::getCreatedAt);
        IPage<ImageRecord> result = imageRecordMapper.selectPage(new Page<>(page, size), wrapper);

        Map<String, Object> map = new HashMap<>();
        map.put("records", result.getRecords());
        map.put("total", result.getTotal());
        map.put("page", result.getCurrent());
        map.put("size", result.getSize());
        return map;
    }

    @Override
    public void toggleVisibility(Long imageId, Long userId) {
        ImageRecord record = imageRecordMapper.selectById(imageId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作");
        }
        record.setVisibility(record.getVisibility() == ImageVisibility.PUBLIC ? ImageVisibility.PRIVATE : ImageVisibility.PUBLIC);
        imageRecordMapper.updateById(record);
    }

    @Override
    public void deleteImage(Long imageId, Long userId) {
        ImageRecord record = imageRecordMapper.selectById(imageId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作");
        }
        imageRecordMapper.deleteById(imageId);
    }

    @Override
    public void deleteTask(Long taskId, Long userId) {
        GenerationTask task = taskMapper.selectById(taskId);
        if (task == null || !task.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作");
        }
        taskMapper.deleteById(taskId);
    }

    @Override
    public Map<String, Object> getImageDetail(Long imageId) {
        ImageRecord record = imageRecordMapper.selectById(imageId);
        if (record == null) throw new RuntimeException("图片不存在");
        imageRecordMapper.update(null,
                new LambdaUpdateWrapper<ImageRecord>()
                        .eq(ImageRecord::getId, imageId)
                        .setSql("view_count = view_count + 1"));
        record.setViewCount(record.getViewCount() + 1);
        Map<String, Object> map = new HashMap<>();
        map.put("id", record.getId());
        map.put("imageUrl", record.getImageUrl());
        map.put("prompt", record.getPrompt());
        map.put("model", record.getModel());
        map.put("type", record.getType());
        map.put("visibility", record.getVisibility());
        map.put("likeCount", record.getLikeCount());
        map.put("viewCount", record.getViewCount());
        map.put("createdAt", record.getCreatedAt());
        return map;
    }

    private void checkDailyLimit(Long userId) {
        LocalDate today = LocalDate.now();
        com.freeimg.entity.DailyUsage usage = dailyUsageMapper.selectOne(
                new LambdaQueryWrapper<com.freeimg.entity.DailyUsage>()
                        .eq(com.freeimg.entity.DailyUsage::getUserId, userId)
                        .eq(com.freeimg.entity.DailyUsage::getUsageDate, today));
        if (usage != null && usage.getGenerateCount() >= dailyLimit) {
            throw new RuntimeException("今日生成次数已用完（" + dailyLimit + "次/天）");
        }
    }
}
