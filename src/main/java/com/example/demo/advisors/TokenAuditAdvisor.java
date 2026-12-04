package com.example.demo.advisors;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;

@Slf4j
public class TokenAuditAdvisor implements CallAdvisor {

    // @Override означає, що ми реалізуємо стандартний метод інтерфейсу CallAdvisor зі Spring AI.
// Цей метод автоматично викликається щоразу, коли ви робите синхронний запит (.call()) через ChatClient.
    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {

        // 1. Передаємо запит далі по ланцюжку (до інших Advisor-ів, а в кінці — до самої AI-моделі, наприклад Ollama чи OpenAI).
        // Програма чекає тут, поки модель згенерує відповідь, і зберігає результат у змінну chatClientResponse.
        ChatClientResponse chatClientResponse = callAdvisorChain.nextCall(chatClientRequest);

        // 2. Дістаємо з обгортки саму відповідь моделі (текст відповіді + технічні метадані).
        ChatResponse chatResponse = chatClientResponse.chatResponse();

        // 3. Перевіряємо, чи повернула модель метадані (службову інформацію про запит: модель, причину зупинки, токени).
        // Перевірка != null захищає програму від помилки NullPointerException, якщо модель нічого не надіслала.
        if (chatResponse.getMetadata() != null) {

            // 4. Витягуємо з метаданих об'єкт Usage — статистику використання токенів
            // (скільки токенів пішло на наше питання, скільки на відповідь і скільки всього).
            Usage usage = chatResponse.getMetadata().getUsage();

            // 5. Перевіряємо, чи є статистика токенів (деякі локальні моделі або помилки можуть повертати null).
            if (usage != null) {
                // 6. Виводимо в консоль/лог інформацію про використані токени.
                // Фігурні дужки {} — це місце, куди підставиться текст з usage.toString().
                log.info("Token usage details : {}", usage.toString());
            }
        }

        // 7. Повертаємо відповідь моделі далі у ваш контролер чи сервіс без змін,
        // щоб користувач отримав свій текст.
        return chatClientResponse;
    }
    
    @Override
    public String getName() {
        return "TokenAuditAdvisor";
    }

    @Override
    public int getOrder() {
        return 1;
    }
}
