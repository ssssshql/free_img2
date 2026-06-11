package com.freeimg.service;

import java.util.Map;

public interface RankingService {
    Map<String, Object> getRanking(String type, int page, int size);
}
