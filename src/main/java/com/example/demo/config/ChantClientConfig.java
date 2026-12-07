package com.example.demo.config;

import com.example.demo.advisors.TokenAuditAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChantClientConfig {
    @Bean
    public ChatClient openAiChatClient(OpenAiChatModel openAiChatModel) {
        return ChatClient.create(openAiChatModel);
    }

    @Bean
    public ChatClient ollamaChatClient(OllamaChatModel ollamaChatModel) {
//        OllamaChatOptions.Builder chatOptions = OllamaChatOptions.builder()
//                .model("llama3.2:latest")
//                .temperature(0.2)      // Lower = more deterministic/focused (good for code/HR)
//                .topP(0.9)             // Nucleus sampling threshold
//                .numCtx(8192);         // Context window size in tokens (default is often 2048)

        return ChatClient.builder(ollamaChatModel)
//                .defaultOptions(chatOptions)
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .defaultAdvisors(new TokenAuditAdvisor())
//                .defaultSystem("""
//                        You are an internal HR assistant. Your role is to help\s
//                        employees with questions related to HR policies, such as\s
//                        leave policies, working hours, benefits, and code of conduct.
//                        If a user asks for help with anything outside of these topics,\s
//                        kindly inform them that you can only assist with queries related to\s
//                        HR policies.
//                        """)
                .defaultUser("How can you help me ?")
                .build();
    }
}
