package com.example.demo.controllers;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DefaultAdvisorsController {
    private final ChatClient ollamaChatClient;

    public DefaultAdvisorsController(@Qualifier("ollamaChatClient") ChatClient ollamaChatClient) {
        this.ollamaChatClient = ollamaChatClient;
    }

    @Value("classpath:/templates/systemPromptStuffing.st")
    Resource systemPromptStuffing;

    @GetMapping("/ollama/advisors")
    public String promptStuffingMessage(@RequestParam("message") String message) {
        return ollamaChatClient
                .prompt()
                .system(systemPromptStuffing)
                .user(message)
                .call()
                .content();
    }
}
