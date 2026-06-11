package com.freeimg.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.freeimg.entity.SiteConfig;
import com.freeimg.mapper.SiteConfigMapper;
import com.freeimg.service.ChatService;
import com.freeimg.service.ChatService.ChatMessageDto;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.PartialResponse;
import dev.langchain4j.model.chat.response.PartialResponseContext;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import dev.langchain4j.model.chat.response.StreamingHandle;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final SiteConfigMapper siteConfigMapper;

    @Value("${freeimg.api.base-url}")
    private String apiBaseUrl;

    @Value("${freeimg.api.api-key}")
    private String apiKey;

    private static final String SYSTEM_PROMPT = "You are a helpful assistant.";

    @Override
    public SseEmitter chatStream(Long userId, List<ChatMessageDto> messages, String systemPrompt) {
        SseEmitter emitter = new SseEmitter(0L);
        AtomicBoolean cancelled = new AtomicBoolean(false);
        AtomicReference<StreamingHandle> streamingHandle = new AtomicReference<>();
        Runnable cancelStream = () -> {
            cancelled.set(true);
            StreamingHandle handle = streamingHandle.get();
            if (handle != null && !handle.isCancelled()) {
                handle.cancel();
            }
        };
        emitter.onCompletion(cancelStream);
        emitter.onTimeout(cancelStream);
        emitter.onError(error -> cancelStream.run());

        Map<String, String> config = loadChatConfig();

        String model = config.getOrDefault("chat_model", "grok-4.3");

        try {
            OpenAiStreamingChatModel chatModel = OpenAiStreamingChatModel.builder()
                    .baseUrl(chatBaseUrl())
                    .apiKey(apiKey)
                    .modelName(model)
                    .build();

            List<ChatMessage> chatMessages = new ArrayList<>();
            String prompt = (systemPrompt != null && !systemPrompt.isBlank()) ? systemPrompt : SYSTEM_PROMPT;
            chatMessages.add(SystemMessage.from(prompt));
            for (ChatMessageDto msg : messages) {
                if ("user".equals(msg.role())) {
                    chatMessages.add(UserMessage.from(msg.content()));
                } else if ("assistant".equals(msg.role())) {
                    chatMessages.add(AiMessage.from(msg.content()));
                }
            }

            chatModel.chat(chatMessages, new StreamingChatResponseHandler() {
                @Override
                public void onPartialResponse(PartialResponse partialResponse, PartialResponseContext context) {
                    streamingHandle.compareAndSet(null, context.streamingHandle());
                    if (cancelled.get()) {
                        context.streamingHandle().cancel();
                        return;
                    }
                    try {
                        emitter.send(SseEmitter.event()
                                .data(Map.of("content", partialResponse.text(), "done", false)));
                    } catch (Exception e) {
                        log.warn("SSE send failed", e);
                        cancelled.set(true);
                        context.streamingHandle().cancel();
                    }
                }

                @Override
                public void onCompleteResponse(ChatResponse completeResponse) {
                    if (cancelled.get()) return;
                    try {
                        emitter.send(SseEmitter.event()
                                .data(Map.of("content", "", "done", true)));
                        emitter.complete();
                    } catch (Exception e) {
                        log.warn("SSE complete failed", e);
                    }
                }

                @Override
                public void onError(Throwable error) {
                    if (cancelled.get()) return;
                    log.error("Chat stream error", error);
                    try {
                        emitter.send(SseEmitter.event()
                                .data(Map.of("content", "聊天出错: " + error.getMessage(), "done", true)));
                        emitter.complete();
                    } catch (Exception e) {
                        log.warn("SSE error send failed", e);
                    }
                }
            });

        } catch (Exception e) {
            log.error("Failed to init chat model", e);
            try {
                emitter.send(SseEmitter.event()
                        .data(Map.of("content", "聊天服务初始化失败: " + e.getMessage(), "done", true)));
                emitter.complete();
            } catch (Exception ignored) {}
        }

        return emitter;
    }

    private String chatBaseUrl() {
        String baseUrl = apiBaseUrl;
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        if (baseUrl.endsWith("/v1/chat/completions")) {
            return baseUrl.substring(0, baseUrl.length() - "/chat/completions".length());
        }
        if (baseUrl.endsWith("/v1")) {
            return baseUrl;
        }
        return baseUrl + "/v1";
    }

    private Map<String, String> loadChatConfig() {
        List<SiteConfig> configs = siteConfigMapper.selectList(null);
        Map<String, String> map = new HashMap<>();
        for (SiteConfig c : configs) {
            map.put(c.getConfigKey(), c.getConfigValue());
        }
        return map;
    }
}
