package com.example.demo.controllers;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.core.io.Resource;

@RestController
@RequestMapping("/api")
public class PromptTemplateController {
    private final ChatClient ollamaChatClient;

    public PromptTemplateController(@Qualifier("ollamaChatClient") ChatClient ollamaChatClient) {
        this.ollamaChatClient = ollamaChatClient;
    }

    @Value("classpath:/templates/userPromptTemplate.st")
    Resource userPromptTemplate;

    @GetMapping("/ollama/email")
    public String ollamaChat(
            @RequestParam("customerName") String customerName,
            @RequestParam("customerMessage") String customerMessage
    ) {
        return ollamaChatClient
                .prompt()
                .system(
                        """
                                     You are a professional customer service assistant which helps drafting email
                                     responses to improve the productivity of the customer support team
                                     """
                 )
                .user(promptTemplate ->
                        promptTemplate.text(userPromptTemplate)
                                .param("customerName", customerName)
                                .param("customerMessage", customerMessage)
                        )
                .call()
                .content();
    }

}
