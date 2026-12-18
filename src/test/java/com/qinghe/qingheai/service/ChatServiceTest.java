package com.qinghe.qingheai.service;

import com.qinghe.qingheai.client.ModelGateway;
import com.qinghe.qingheai.exception.ChatTimeOutException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.SocketTimeoutException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ChatServiceTest {
    SocketTimeoutException socketTimeoutException = new SocketTimeoutException("TEST_TIMEOUT_42");
    @Mock
    private ModelGateway modelGateway;
    @InjectMocks
    private ChatService chatService;
    @Test
    public void testChat() {
        when(modelGateway.chat("你好")).thenReturn("你好，青禾");
        String result = chatService.chat("你好");
        assertEquals("你好，青禾", result);
        verify(modelGateway, times(1)).chat("你好");

    }
    @Test
    void testTimeOut(){
        when(modelGateway.chat("你好")).thenThrow(new RuntimeException(socketTimeoutException));

        assertThrows(ChatTimeOutException.class,()->chatService.chat("你好"));
        verify(modelGateway, times(1)).chat("你好");
    }


    @Test
    void preservesOriginalExceptionWhenOnlyMessageContainsTimeout() {
        IllegalStateException expected = new IllegalStateException("Invalid timeout configuration");
        when(modelGateway.chat("你好")).thenThrow(expected);

        IllegalStateException actual = assertThrowsExactly(
                IllegalStateException.class, () -> chatService.chat("你好"));

        // 必须原样抛出，重新创建同类型、同消息的异常也不通过。
        assertSame(expected, actual);
        verify(modelGateway).chat("你好");
    }
}
