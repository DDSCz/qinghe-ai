package com.qinghe.qingheai.service;

import com.qinghe.qingheai.client.ModelGateway;
import com.qinghe.qingheai.exception.ChatTimeOutException;
import com.qinghe.qingheai.exception.InvalidChatMessageException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.SocketTimeoutException;

@Service
public class ChatService {

    @Autowired
   private ModelGateway modelGateway;

    public String chat(String message) {
        if(message==null||message.isBlank()){
            throw new InvalidChatMessageException("消息不能为空");
        }
        try {
            return modelGateway.chat(message);
        } catch (RuntimeException e) {
            if (isTimeout(e)) {
                throw new ChatTimeOutException("Chat timed out");
            }
            throw e;
        }
        }

    private boolean isTimeout(Throwable e) {
       while (e!= null) {
           if(e instanceof SocketTimeoutException){
               return true;
           }
           e = e.getCause();
       }
       return false;
    }
}
