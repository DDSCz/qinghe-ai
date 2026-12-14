package com.qinghe.qingheai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ChatClient chatClient;

    //构造器注入
    public ChatService(ChatClient.Builder builder){
        this.chatClient = builder.build();
    }

    //调用大模型
    public String chat(String message){
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }
}
