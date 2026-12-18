package com.qinghe.qingheai.client;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;



@Component
public class SpringAiModelGateway implements ModelGateway {

    private final ChatClient chatClient;
    public SpringAiModelGateway(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }
    @Override
    public String chat(String message) {
       String content = chatClient.prompt()
                .user(message)
                .call()
                .content();
        return content;
    }
}
