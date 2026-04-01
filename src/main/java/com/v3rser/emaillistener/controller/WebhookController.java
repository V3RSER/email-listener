package com.v3rser.emaillistener.controller;

import com.v3rser.emaillistener.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/webhook")
public class WebhookController {

    private final EmailService service;

    @GetMapping
    public Mono<String> validate(@RequestParam("validationToken") String token) {
        return Mono.just(token);
    }

    @PostMapping
    public Mono<ResponseEntity<Void>> receive(@RequestBody String body) {
        return service.processWebhook(body)
                .thenReturn(ResponseEntity.ok().build());
    }
}