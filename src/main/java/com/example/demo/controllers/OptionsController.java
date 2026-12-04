package com.example.demo.controllers;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class OptionsController {
    private final ChatClient ollamaChatClient;

    public OptionsController(@Qualifier("ollamaChatClient") ChatClient ollamaChatClient) {
        this.ollamaChatClient = ollamaChatClient;
    }

    @GetMapping("/ollama/options")
    public String askWithCustomOptions(String question) {
        return ollamaChatClient.prompt()
                .user(question)
                .options(OllamaChatOptions.builder()
                        .temperature(0.7) // Higher creativity for this specific call
                        .numPredict(500)  // Max tokens to generate in response
                    )
                .call()
                .content();
    }
}
