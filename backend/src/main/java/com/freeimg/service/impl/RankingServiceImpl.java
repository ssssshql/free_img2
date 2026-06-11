package com.freeimg.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.freeimg.common.ImageVisibility;
import com.freeimg.entity.ImageRecord;
import com.freeimg.entity.User;
import com.freeimg.mapper.ImageRecordMapper;
import com.freeimg.mapper.UserMapper;
import com.freeimg.service.RankingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RankingServiceImpl implements RankingService {

    private final ImageRecordMapper imageRecordMapper;
    private final UserMapper userMapper;

    @Override
    public Map<String, Object> getRanking(String type, int page, int size) {
        LambdaQueryWrapper<ImageRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ImageRecord::getVisibility, ImageVisibility.PUBLIC);
        wrapper.gt(ImageRecord::getLikeCount, 0);

        if ("views".equals(type)) {
            wrapper.orderByDesc(ImageRecord::getViewCount);
        } else {
            wrapper.orderByDesc(ImageRecord::getLikeCount);
        }

        IPage<ImageRecord> result = imageRecordMapper.selectPage(new Page<>(page, size), wrapper);

        var records = result.getRecords().stream().map(record -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", record.getId());
            item.put("imageUrl", record.getImageUrl());
            item.put("prompt", record.getPrompt());
            item.put("likeCount", record.getLikeCount());
            item.put("viewCount", record.getViewCount());
            item.put("createdAt", record.getCreatedAt());
            User user = userMapper.selectById(record.getUserId());
            if (user != null) {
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
}
