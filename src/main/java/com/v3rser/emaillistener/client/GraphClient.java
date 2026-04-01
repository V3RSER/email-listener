package com.v3rser.emaillistener.client;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class GraphClient {

    private final WebClient client = WebClient.builder()
            .baseUrl("https://graph.microsoft.com/v1.0")
            .build();

    public Mono<String> getMessage(String token, String messageId) {
        return client.get()
                .uri("/me/messages/" + messageId)
                .headers(h -> h.setBearerAuth(token))
                .retrieve()
                .bodyToMono(String.class);
    }
}