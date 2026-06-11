package com.freeimg.service;

import java.util.List;

public interface ThirdPartyApiService {
    List<String> generateImage(String prompt, String model, int n, String size);
    List<String> editImage(String prompt, String model, int n, String size, byte[] imageData, String filename);
    List<String> editImageByUrl(String prompt, String model, int n, String size, String imageUrl);
}
