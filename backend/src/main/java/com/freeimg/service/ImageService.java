package com.freeimg.service;

import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

public interface ImageService {
    Long generate(Long userId, String prompt, String model, int n, String size, Map<String, Object> params);
    Long edit(Long userId, String prompt, String model, MultipartFile image, int n, String size, Map<String, Object> params);
    Long editByUrl(Long userId, String prompt, String model, String imageUrl, int n, String size);
    Map<String, Object> getTask(Long taskId);
    Map<String, Object> getMyImages(Long userId, int page, int size, Integer visibility);
    Map<String, Object> getMyTasks(Long userId, int page, int size);
    void toggleVisibility(Long imageId, Long userId);
    void deleteImage(Long imageId, Long userId);
    void deleteTask(Long taskId, Long userId);
    Map<String, Object> getImageDetail(Long imageId);
}
