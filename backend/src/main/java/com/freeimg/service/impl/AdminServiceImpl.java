package com.freeimg.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.freeimg.entity.InviteCode;
import com.freeimg.entity.PromptTemplate;
import com.freeimg.entity.User;
import com.freeimg.entity.ImageRecord;
import com.freeimg.mapper.InviteCodeMapper;
import com.freeimg.mapper.PromptTemplateMapper;
import com.freeimg.mapper.UserMapper;
import com.freeimg.mapper.ImageRecordMapper;
import com.freeimg.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final InviteCodeMapper inviteCodeMapper;
    private final PromptTemplateMapper promptTemplateMapper;
    private final UserMapper userMapper;
    private final ImageRecordMapper imageRecordMapper;

    @Override
    public String generateInviteCode(Long adminId, int maxUses) {
        InviteCode code = new InviteCode();
        code.setCode(UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        code.setCreatedBy(adminId);
        code.setMaxUses(maxUses);
        code.setUseCount(0);
        code.setStatus(0);
        inviteCodeMapper.insert(code);
        return code.getCode();
    }

    @Override
    public IPage<InviteCode> listInviteCodes(int page, int size) {
        return inviteCodeMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<InviteCode>().orderByDesc(InviteCode::getCreatedAt));
    }

    @Override
    public void disableInviteCode(Long id) {
        InviteCode code = inviteCodeMapper.selectById(id);
        if (code != null) {
            code.setStatus(2);
            inviteCodeMapper.updateById(code);
        }
    }

    @Override
    public IPage<PromptTemplate> listPromptTemplates(int page, int size, String category) {
        LambdaQueryWrapper<PromptTemplate> wrapper = new LambdaQueryWrapper<>();
        if (category != null && !category.isBlank()) {
            wrapper.eq(PromptTemplate::getCategory, category);
        }
        wrapper.orderByAsc(PromptTemplate::getSortOrder);
        return promptTemplateMapper.selectPage(new Page<>(page, size), wrapper);
    }

    @Override
    public void createPromptTemplate(PromptTemplate template) {
        promptTemplateMapper.insert(template);
    }

    @Override
    public void updatePromptTemplate(PromptTemplate template) {
        promptTemplateMapper.updateById(template);
    }

    @Override
    public void deletePromptTemplate(Long id) {
        promptTemplateMapper.deleteById(id);
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userMapper.selectCount(null));
        stats.put("pendingUsers", userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getStatus, 0)));
        stats.put("totalImages", imageRecordMapper.selectCount(null));
        return stats;
    }
}
