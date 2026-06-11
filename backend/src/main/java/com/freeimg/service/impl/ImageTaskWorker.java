package com.freeimg.service.impl;

import com.freeimg.common.ImageVisibility;
import com.freeimg.common.TaskStatus;
import com.freeimg.entity.DailyUsage;
import com.freeimg.entity.GenerationTask;
import com.freeimg.entity.ImageRecord;
import com.freeimg.mapper.DailyUsageMapper;
import com.freeimg.mapper.GenerationTaskMapper;
import com.freeimg.mapper.ImageRecordMapper;
import com.freeimg.service.ThirdPartyApiService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ImageTaskWorker {

    private final GenerationTaskMapper taskMapper;
    private final ImageRecordMapper imageRecordMapper;
    private final DailyUsageMapper dailyUsageMapper;
    private final ThirdPartyApiService thirdPartyApiService;

    @Value("${freeimg.image.base-url:}")
    private String imageBaseUrl;

    private String replaceImageUrl(String url) {
        if (imageBaseUrl == null || imageBaseUrl.isBlank()) return url;
        try {
            URI original = URI.create(url);
            URI base = URI.create(imageBaseUrl);
            return new URI(base.getScheme(), base.getAuthority(), original.getPath(), original.getQuery(), original.getFragment()).toString();
        } catch (Exception e) {
            return url;
        }
    }
    private final ObjectMapper objectMapper;

    @Async("imageTaskExecutor")
    public void processGeneration(Long taskId, String prompt, String model, int n, String size) {
        GenerationTask task = taskMapper.selectById(taskId);
        task.setStatus(TaskStatus.PROCESSING);
        taskMapper.updateById(task);

        try {
            List<String> imageUrls = thirdPartyApiService.generateImage(prompt, model, n, size);

            Long firstRecordId = null;
            for (String url : imageUrls) {
                ImageRecord record = new ImageRecord();
                record.setUserId(task.getUserId());
                record.setPrompt(prompt);
                record.setImageUrl(replaceImageUrl(url));
                record.setModel(model);
                record.setType(0);
                record.setVisibility(ImageVisibility.PUBLIC);
                record.setLikeCount(0);
                record.setViewCount(0);
                imageRecordMapper.insert(record);
                if (firstRecordId == null) firstRecordId = record.getId();
            }

            task.setImageRecordId(firstRecordId);
            if (imageUrls.size() > 1) {
                List<String> replacedUrls = imageUrls.stream().map(this::replaceImageUrl).toList();
                task.setImageUrls(objectMapper.writeValueAsString(replacedUrls));
            }
            task.setStatus(TaskStatus.SUCCESS);
            taskMapper.updateById(task);

            incrementDailyUsage(task.getUserId());
        } catch (Exception e) {
            log.error("图片生成失败, taskId={}", taskId, e);
            task.setStatus(TaskStatus.FAILED);
            task.setErrorMessage(e.getMessage());
            taskMapper.updateById(task);
        }
    }

    @Async("imageTaskExecutor")
    public void processEdit(Long taskId, String prompt, String model, int n, String size, byte[] imageData, String filename) {
        GenerationTask task = taskMapper.selectById(taskId);
        task.setStatus(TaskStatus.PROCESSING);
        taskMapper.updateById(task);

        try {
            List<String> imageUrls = thirdPartyApiService.editImage(prompt, model, n, size, imageData, filename);

            Long firstRecordId = null;
            for (String url : imageUrls) {
                ImageRecord record = new ImageRecord();
                record.setUserId(task.getUserId());
                record.setPrompt(prompt);
                record.setImageUrl(replaceImageUrl(url));
                record.setModel(model);
                record.setType(1);
                record.setVisibility(ImageVisibility.PUBLIC);
                record.setLikeCount(0);
                record.setViewCount(0);
                imageRecordMapper.insert(record);
                if (firstRecordId == null) firstRecordId = record.getId();
            }

            task.setImageRecordId(firstRecordId);
            if (imageUrls.size() > 1) {
                List<String> replacedUrls = imageUrls.stream().map(this::replaceImageUrl).toList();
                task.setImageUrls(objectMapper.writeValueAsString(replacedUrls));
            }
            task.setStatus(TaskStatus.SUCCESS);
            taskMapper.updateById(task);

            incrementDailyUsage(task.getUserId());
        } catch (Exception e) {
            log.error("图片编辑失败, taskId={}", taskId, e);
            task.setStatus(TaskStatus.FAILED);
            task.setErrorMessage(e.getMessage());
            taskMapper.updateById(task);
        }
    }

    @Async("imageTaskExecutor")
    public void processEditByUrl(Long taskId, String prompt, String model, int n, String size, String imageUrl) {
        GenerationTask task = taskMapper.selectById(taskId);
        task.setStatus(TaskStatus.PROCESSING);
        taskMapper.updateById(task);

        try {
            List<String> imageUrls = thirdPartyApiService.editImageByUrl(prompt, model, n, size, imageUrl);

            Long firstRecordId = null;
            for (String url : imageUrls) {
                ImageRecord record = new ImageRecord();
                record.setUserId(task.getUserId());
                record.setPrompt(prompt);
                record.setImageUrl(replaceImageUrl(url));
                record.setModel(model);
                record.setType(1);
                record.setVisibility(ImageVisibility.PUBLIC);
                record.setLikeCount(0);
                record.setViewCount(0);
                imageRecordMapper.insert(record);
                if (firstRecordId == null) firstRecordId = record.getId();
            }

            task.setImageRecordId(firstRecordId);
            if (imageUrls.size() > 1) {
                List<String> replacedUrls = imageUrls.stream().map(this::replaceImageUrl).toList();
                task.setImageUrls(objectMapper.writeValueAsString(replacedUrls));
            }
            task.setStatus(TaskStatus.SUCCESS);
            taskMapper.updateById(task);

            incrementDailyUsage(task.getUserId());
        } catch (Exception e) {
            log.error("图片编辑失败(URL), taskId={}", taskId, e);
            task.setStatus(TaskStatus.FAILED);
            task.setErrorMessage(e.getMessage());
            taskMapper.updateById(task);
        }
    }

    private void incrementDailyUsage(Long userId) {
        LocalDate today = LocalDate.now();
        DailyUsage usage = dailyUsageMapper.selectOne(
                new LambdaQueryWrapper<DailyUsage>()
                        .eq(DailyUsage::getUserId, userId)
                        .eq(DailyUsage::getUsageDate, today));
        if (usage == null) {
            usage = new DailyUsage();
            usage.setUserId(userId);
            usage.setUsageDate(today);
            usage.setGenerateCount(1);
            dailyUsageMapper.insert(usage);
        } else {
            usage.setGenerateCount(usage.getGenerateCount() + 1);
            dailyUsageMapper.updateById(usage);
        }
    }
}
