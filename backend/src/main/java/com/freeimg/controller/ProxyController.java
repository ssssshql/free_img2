package com.freeimg.controller;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/proxy")
public class ProxyController {

    private static final List<String> ALLOWED_HOSTS = List.of(
            "images.meigen.ai",
            "pbs.twimg.com"
    );

    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/image")
    public ResponseEntity<byte[]> proxyImage(@RequestParam String url) {
        try {
            URI uri = URI.create(url);
            String host = uri.getHost();
            if (host == null || ALLOWED_HOSTS.stream().noneMatch(h -> host.equals(h) || host.endsWith("." + h))) {
                return ResponseEntity.badRequest().build();
            }

            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Mozilla/5.0");
            HttpEntity<Void> req = new HttpEntity<>(headers);

            ResponseEntity<byte[]> resp = restTemplate.exchange(url, HttpMethod.GET, req, byte[].class);

            HttpHeaders respHeaders = new HttpHeaders();
            respHeaders.setContentType(resp.getHeaders().getContentType());
            respHeaders.setCacheControl("public, max-age=86400");
            return new ResponseEntity<>(resp.getBody(), respHeaders, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
