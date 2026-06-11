package com.freeimg.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.freeimg.entity.ImageRecord;
import com.freeimg.entity.LikeRecord;
import com.freeimg.mapper.ImageRecordMapper;
import com.freeimg.mapper.LikeRecordMapper;
import com.freeimg.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final LikeRecordMapper likeRecordMapper;
    private final ImageRecordMapper imageRecordMapper;

    @Override
    @Transactional
    public void like(Long userId, Long imageId) {
        LikeRecord existing = likeRecordMapper.selectOne(
                new LambdaQueryWrapper<LikeRecord>()
                        .eq(LikeRecord::getUserId, userId)
                        .eq(LikeRecord::getImageId, imageId));
        if (existing != null) return;

        LikeRecord like = new LikeRecord();
        like.setUserId(userId);
        like.setImageId(imageId);
        likeRecordMapper.insert(like);

        imageRecordMapper.selectById(imageId);
        imageRecordMapper.update(null,
                new LambdaUpdateWrapper<ImageRecord>()
                        .eq(ImageRecord::getId, imageId)
                        .setSql("like_count = like_count + 1"));
    }

    @Override
    @Transactional
    public void unlike(Long userId, Long imageId) {
        int deleted = likeRecordMapper.delete(
                new LambdaQueryWrapper<LikeRecord>()
                        .eq(LikeRecord::getUserId, userId)
                        .eq(LikeRecord::getImageId, imageId));
        if (deleted > 0) {
            imageRecordMapper.update(null,
                    new LambdaUpdateWrapper<ImageRecord>()
                            .eq(ImageRecord::getId, imageId)
                            .setSql("like_count = GREATEST(like_count - 1, 0)"));
        }
    }

    @Override
    public Map<String, Object> getMyFavorites(Long userId, int page, int size) {
        IPage<LikeRecord> likes = likeRecordMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<LikeRecord>()
                        .eq(LikeRecord::getUserId, userId)
                        .orderByDesc(LikeRecord::getCreatedAt));

        var records = likes.getRecords().stream().map(like -> {
            ImageRecord img = imageRecordMapper.selectById(like.getImageId());
            if (img == null) return null;
            Map<String, Object> item = new HashMap<>();
            item.put("id", img.getId());
            item.put("imageUrl", img.getImageUrl());
            item.put("prompt", img.getPrompt());
            item.put("likeCount", img.getLikeCount());
            item.put("createdAt", img.getCreatedAt());
            return item;
        }).filter(item -> item != null).toList();

        Map<String, Object> map = new HashMap<>();
        map.put("records", records);
        map.put("total", likes.getTotal());
        map.put("page", likes.getCurrent());
        map.put("size", likes.getSize());
        return map;
    }

    @Override
    public boolean isLiked(Long userId, Long imageId) {
        return likeRecordMapper.selectCount(
                new LambdaQueryWrapper<LikeRecord>()
                        .eq(LikeRecord::getUserId, userId)
                        .eq(LikeRecord::getImageId, imageId)) > 0;
    }
}
