package com.freeimg.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.freeimg.entity.InviteCode;
import com.freeimg.entity.PromptTemplate;

import java.util.Map;

public interface AdminService {
    String generateInviteCode(Long adminId, int maxUses);
    IPage<InviteCode> listInviteCodes(int page, int size);
    void disableInviteCode(Long id);
    IPage<PromptTemplate> listPromptTemplates(int page, int size, String category);
    void createPromptTemplate(PromptTemplate template);
    void updatePromptTemplate(PromptTemplate template);
    void deletePromptTemplate(Long id);
    Map<String, Object> getStats();
}
