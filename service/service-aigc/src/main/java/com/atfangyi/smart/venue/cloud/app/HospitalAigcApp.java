package com.atfangyi.smart.venue.cloud.app;

import com.atfangyi.smart.venue.cloud.prompt.SystemPrompt;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.HashMap;
import java.util.Optional;

/**
 * @Author fang yi
 * @Description // TODO
 * @Date 2026/1/8 16:05
 * @Version 1.0
 */
@SuppressWarnings({"all"})
@Component
public class HospitalAigcApp {
    private final ChatClient chatClient;
    private static final HashMap<String, String> map = new HashMap<>();

    public HospitalAigcApp(ChatModel dashScopeChatModel, VectorStore hospitalVectorStore) {
        chatClient = ChatClient.builder(dashScopeChatModel)
                .defaultAdvisors(new MessageChatMemoryAdvisor(new InMemoryChatMemory()), new QuestionAnswerAdvisor(hospitalVectorStore))
                .defaultSystem(SystemPrompt.SYSTEM_PROMPT)
                .build();
    }

    public Flux<String>  chat(String question) {
        return chatClient.prompt()
                .user(question)
                .stream()
                .chatResponse()
                .doFirst(() -> map.put("stop", "true"))
                .doOnComplete(() -> map.remove("stop"))
                .doOnError(throwable -> map.remove("stop"))
                .takeWhile(s -> Optional.ofNullable(map.get("stop")).map(stop -> !stop.isEmpty())
                        .orElse(false))
                .map(chatResponse -> chatResponse.getResult().getOutput().getText());

    }

    public void stop() {
        this.map.remove("stop");
    }

}
