package com.aichat.service;

import com.aichat.dto.AiChatRequest;
import com.aichat.dto.AiChatResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiService {
    private final WebClient.Builder webClientBuilder;

    @Value("${ai.service.url}")
    private String aiServiceUrl;

    private WebClient getWebClient() {
        return webClientBuilder
                .baseUrl(aiServiceUrl)
                .build();
    }

    public AiChatResponse chat(AiChatRequest request) {
        try {
            log.info("调用AI服务: {}", aiServiceUrl);
            
            AiChatResponse response = getWebClient()
                    .post()
                    .uri("/ai/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(AiChatResponse.class)
                    .timeout(Duration.ofSeconds(60))
                    .block();

            log.info("AI服务响应成功: traceId={}", response != null ? response.getTraceId() : "null");
            return response;
        } catch (WebClientResponseException e) {
            log.error("AI服务调用失败: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw new RuntimeException("AI服务调用失败: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("AI服务调用异常", e);
            throw new RuntimeException("AI服务调用异常: " + e.getMessage(), e);
        }
    }
}
