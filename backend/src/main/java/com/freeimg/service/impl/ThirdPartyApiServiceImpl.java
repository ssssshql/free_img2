package com.freeimg.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.freeimg.service.ThirdPartyApiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ThirdPartyApiServiceImpl implements ThirdPartyApiService {

    private final WebClient imageApiClient;
    private final ObjectMapper objectMapper;

    @Override
    public List<String> generateImage(String prompt, String model, int n, String size) {
        Map<String, Object> body = Map.of(
                "model", model,
                "prompt", prompt,
                "n", n,
                "size", size,
                "response_format", "url"
        );

        try {
            String responseStr = imageApiClient.post()
                    .uri("/v1/images/generations")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            return extractImageUrls(responseStr);
        } catch (WebClientResponseException e) {
            throw new RuntimeException(extractErrorMessage(e.getResponseBodyAsString()));
        }
    }

    @Override
    public List<String> editImage(String prompt, String model, int n, String size, byte[] imageData, String filename) {
        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("model", model);
        builder.part("prompt", prompt);
        builder.part("n", String.valueOf(n));
        builder.part("size", size);
        builder.part("image", new ByteArrayResource(imageData) {
            @Override
            public String getFilename() {
                return filename;
            }
        });

        try {
            String responseStr = imageApiClient.post()
                    .uri("/v1/images/edits")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(BodyInserters.fromMultipartData(builder.build()))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            return extractImageUrls(responseStr);
        } catch (WebClientResponseException e) {
            throw new RuntimeException(extractErrorMessage(e.getResponseBodyAsString()));
        }
    }

    @Override
    public List<String> editImageByUrl(String prompt, String model, int n, String size, String imageUrl) {
        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("model", model);
        builder.part("prompt", prompt);
        builder.part("n", String.valueOf(n));
        builder.part("size", size);
        builder.part("image", imageUrl);

        try {
            String responseStr = imageApiClient.post()
                    .uri("/v1/images/edits")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(BodyInserters.fromMultipartData(builder.build()))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            return extractImageUrls(responseStr);
        } catch (WebClientResponseException e) {
            throw new RuntimeException(extractErrorMessage(e.getResponseBodyAsString()));
        }
    }

    private String extractErrorMessage(String body) {
        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode error = root.get("error");
            if (error != null && error.has("message")) {
                return error.get("message").asText();
            }
        } catch (Exception ignored) {}
        return "图片生成失败";
    }

    private List<String> extractImageUrls(String responseStr) {
        try {
            JsonNode root = objectMapper.readTree(responseStr);
            JsonNode data = root.get("data");
            if (data != null && data.isArray() && !data.isEmpty()) {
                List<String> urls = new ArrayList<>();
                for (JsonNode item : data) {
                    urls.add(item.get("url").asText());
                }
                return urls;
            }
            throw new RuntimeException("API返回数据格式异常");
        } catch (Exception e) {
            log.error("解析API响应失败: {}", responseStr, e);
            throw new RuntimeException("解析API响应失败");
        }
    }
}
