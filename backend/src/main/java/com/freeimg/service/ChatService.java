package com.freeimg.service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

public interface ChatService {

    SseEmitter chatStream(Long userId, List<ChatMessageDto> messages, String systemPrompt);

    record ChatMessageDto(String role, String content) {}
}
