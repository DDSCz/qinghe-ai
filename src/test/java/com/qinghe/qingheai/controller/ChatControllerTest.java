package com.qinghe.qingheai.controller;

import com.qinghe.qingheai.client.ModelGateway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;


import java.net.SocketTimeoutException;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest(properties = "spring.ai.deepseek.api-key=test-only")
@AutoConfigureMockMvc
public class ChatControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private ModelGateway modelGateway;

    SocketTimeoutException socketTimeoutException = new SocketTimeoutException("TEST_TIMEOUT_42");


    @Test
    void testChatSuccess() throws Exception {
        when(modelGateway.chat("你好")).thenReturn("你好，青禾");
        mockMvc.perform(post("/chat").contentType(MediaType.APPLICATION_JSON).content("{\"message\": \"你好\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply").value("你好，青禾"));
    }

    @Test
    void testChatTimeout() throws Exception {
        when(modelGateway.chat("你好")).thenThrow(new RuntimeException(socketTimeoutException));
        mockMvc.perform(post("/chat").contentType(MediaType.APPLICATION_JSON).content("{\"message\": \"你好\"}"))
                .andExpect(status().isGatewayTimeout())
                .andExpect(jsonPath("$.exception").doesNotHaveJsonPath())
                .andExpect(content().json("{\"message\":\"模型服务响应超时，请稍后重试\"}", JsonCompareMode.STRICT))
                .andExpect(jsonPath("$.error").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.reply").doesNotHaveJsonPath());

    }
    @Test
    void testBlankMessage() throws Exception {
        mockMvc.perform(post("/chat").contentType(MediaType.APPLICATION_JSON).content("{\"message\": \"    \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("消息不能为空"));
                verifyNoInteractions(modelGateway);
    }
}
