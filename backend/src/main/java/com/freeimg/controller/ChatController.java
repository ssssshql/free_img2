package com.freeimg.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.freeimg.common.Result;
import com.freeimg.service.ChatService;
import com.freeimg.service.ChatService.ChatMessageDto;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/stream")
    public SseEmitter chatStream(@RequestBody ChatRequest request) {
        Long userId = StpUtil.getLoginIdAsLong();
        return chatService.chatStream(userId, request.getMessages(), request.getSystemPrompt());
    }

    @Data
    public static class ChatRequest {
        private List<ChatMessageDto> messages;
        private String systemPrompt;
    }
}
