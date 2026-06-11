package com.freeimg.service;

import java.util.Map;

public interface GalleryService {
    Map<String, Object> getPublicGallery(int page, int size, String sortBy);
    Map<String, Object> getPublicGallery(int page, int size, String sortBy, Long userId);
    Map<String, Object> getGalleryDetail(Long imageId);
}
