package com.qinghe.qingheai.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;


@SpringBootTest(properties = "spring.ai.deepseek.api-key=test-only")
@AutoConfigureMockMvc
 class OrderControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGetOrderSuccess() throws Exception {

        mockMvc.perform(get("/orders/A01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value("A01"))
                .andExpect(jsonPath("$.userId").value("U1"))
                .andExpect(jsonPath("$.sportProject").value("羽毛球"));
    }
    @Test
    void testNotFound() throws  Exception{
        mockMvc.perform(get("/orders/A99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Order not found"));
    }

    @Test
    void testAccessDenied() throws Exception{
        mockMvc.perform(get("/orders/B01"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Access denied"))
                .andExpect(jsonPath("$.orderId").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.userId").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.sportProject").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.orderTime").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.orderStatus").doesNotHaveJsonPath());
    }
}

