package com.freeimg.service;

import java.util.Map;

public interface FavoriteService {
    void like(Long userId, Long imageId);
    void unlike(Long userId, Long imageId);
    Map<String, Object> getMyFavorites(Long userId, int page, int size);
    boolean isLiked(Long userId, Long imageId);
}
