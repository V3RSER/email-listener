package com.v3rser.emaillistener.service;

import com.v3rser.emaillistener.client.GraphClient;
import com.v3rser.emaillistener.repository.UserTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final UserTokenRepository repo;
    private final GraphClient graphClient;
    private final ObjectMapper mapper;
    private final WebClient apiClient = WebClient.create("https://tu-api.com");

    public Mono<Void> processWebhook(String body) {
        try {
            JsonNode json = mapper.readTree(body);

            return Flux.fromIterable(json.get("value"))
                    .flatMap(event -> {

                        String resource = event.get("resource").asString();
                        String messageId = resource.split("/Messages/")[1];

                        return Mono.fromCallable(repo::findAll)
                                .subscribeOn(Schedulers.boundedElastic())
                                .flatMapMany(Flux::fromIterable)
                                .flatMap(user ->
                                        graphClient.getMessage(user.getAccessToken(), messageId)
                                                .flatMap(this::processEmail)
                                );
                    })
                    .then();

        } catch (Exception _) {
            return Mono.empty();
        }
    }

    private Mono<Void> processEmail(String emailJson) {

        if (emailJson.contains("RappiCard") &&
                emailJson.contains("Resumen de transacción")) {

            System.out.println("💳 Compra detectada");

            return apiClient.post()
                    .uri("/endpoint")
                    .bodyValue(emailJson)
                    .retrieve()
                    .bodyToMono(Void.class);
        }

        return Mono.empty();
    }
}