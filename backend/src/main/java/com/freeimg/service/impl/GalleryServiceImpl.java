package com.freeimg.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.freeimg.common.ImageVisibility;
import com.freeimg.entity.ImageRecord;
import com.freeimg.entity.LikeRecord;
import com.freeimg.entity.User;
import com.freeimg.mapper.ImageRecordMapper;
import com.freeimg.mapper.LikeRecordMapper;
import com.freeimg.mapper.UserMapper;
import com.freeimg.service.GalleryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GalleryServiceImpl implements GalleryService {

    private final ImageRecordMapper imageRecordMapper;
    private final UserMapper userMapper;
    private final LikeRecordMapper likeRecordMapper;

    @Override
    public Map<String, Object> getPublicGallery(int page, int size, String sortBy) {
        return getPublicGallery(page, size, sortBy, null);
    }

    @Override
    public Map<String, Object> getPublicGallery(int page, int size, String sortBy, Long userId) {
        LambdaQueryWrapper<ImageRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ImageRecord::getVisibility, ImageVisibility.PUBLIC);
        if ("likes".equals(sortBy)) {
            wrapper.orderByDesc(ImageRecord::getLikeCount);
        } else {
            wrapper.orderByDesc(ImageRecord::getCreatedAt);
        }
        IPage<ImageRecord> result = imageRecordMapper.selectPage(new Page<>(page, size), wrapper);

        // 批量查询当前用户的点赞状态
        Set<Long> likedImageIds = new HashSet<>();
        if (userId != null) {
            var likeRecords = likeRecordMapper.selectList(
                    new LambdaQueryWrapper<LikeRecord>()
                            .eq(LikeRecord::getUserId, userId)
                            .in(LikeRecord::getImageId, result.getRecords().stream().map(ImageRecord::getId).toList()));
            likedImageIds = likeRecords.stream().map(LikeRecord::getImageId).collect(Collectors.toSet());
        }

        final Set<Long> finalLikedImageIds = likedImageIds;
        var records = result.getRecords().stream().map(record -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", record.getId());
            item.put("imageUrl", record.getImageUrl());
            item.put("prompt", record.getPrompt());
            item.put("model", record.getModel());
            item.put("likeCount", record.getLikeCount());
            item.put("viewCount", record.getViewCount());
            item.put("liked", finalLikedImageIds.contains(record.getId()));
            item.put("createdAt", record.getCreatedAt());
            User user = userMapper.selectById(record.getUserId());
            if (user != null) {
                item.put("userId", user.getId());
                item.put("username", user.getUsername());
                item.put("nickname", user.getNickname());
                item.put("avatar", user.getAvatar());
            }
            return item;
        }).toList();

        Map<String, Object> map = new HashMap<>();
        map.put("records", records);
        map.put("total", result.getTotal());
        map.put("page", result.getCurrent());
        map.put("size", result.getSize());
        return map;
    }

    @Override
    public Map<String, Object> getGalleryDetail(Long imageId) {
        ImageRecord record = imageRecordMapper.selectById(imageId);
        if (record == null || record.getVisibility() != ImageVisibility.PUBLIC) {
            throw new RuntimeException("图片不存在");
        }
        // 原子更新浏览量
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
        map.put("likeCount", record.getLikeCount());
        map.put("viewCount", record.getViewCount());
        map.put("createdAt", record.getCreatedAt());
        User user = userMapper.selectById(record.getUserId());
        if (user != null) {
            map.put("userId", user.getId());
            map.put("username", user.getUsername());
            map.put("nickname", user.getNickname());
            map.put("avatar", user.getAvatar());
        }
        return map;
    }
}
