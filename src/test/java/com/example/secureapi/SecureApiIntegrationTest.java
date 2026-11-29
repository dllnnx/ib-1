package com.example.secureapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Интеграционные тесты: проверяют вход под демо-пользователем
 * (создаётся DataSeeder при старте), доступ к защищённым эндпоинтам,
 * а также защиту от XSS и запрет доступа без токена.
 */
@SpringBootTest
@AutoConfigureMockMvc
class SecureApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void loginWithBlankFieldsReturnsValidationErrors() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"\", \"password\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.username").exists());
    }

    @Test
    void loginWithWrongPasswordReturnsUnauthorized() throws Exception {
        // alice/bob создаются DataSeeder'ом при старте приложения
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"alice\", \"password\": \"wrongpassword\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid username or password"));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"no-such-user\", \"password\": \"whatever123\"}"))
                .andExpect(status().isUnauthorized())
                // одинаковое сообщение для несуществующего логина и неверного пароля:
                // нельзя перебором выяснять, какие логины существуют
                .andExpect(jsonPath("$.error").value("Invalid username or password"));
    }

    @Test
    void dataEndpointIsProtected() throws Exception {
        mockMvc.perform(get("/api/data"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/data")
                        .header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void fullAuthFlowAndXssEscaping() throws Exception {
        // 1. Вход -> получаем JWT
        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"alice\", \"password\": \"alicepass123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn();
        JsonNode loginBody = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String token = loginBody.get("token").asText();
        assertThat(token).isNotBlank();

        // 2. Доступ к защищённому эндпоинту с валидным токеном:
        //    видны сидированные посты с уже экранированным HTML
        mockMvc.perform(get("/api/data")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.title == 'Welcome to the secure API')]").exists())
                .andExpect(jsonPath("$[?(@.author == 'alice')]").exists());

        // 3. Создание поста с XSS-нагрузкой: <script> должен вернуться экранированным
        String xssPayload = "<script>alert('xss')</script> harmless text";
        MvcResult postResult = mockMvc.perform(post("/api/posts")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"t\", \"content\": \"%s\"}".formatted(xssPayload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.author").value("alice"))
                .andReturn();
        String postBody = postResult.getResponse().getContentAsString();
        assertThat(postBody).contains("&lt;script&gt;");
        assertThat(postBody).doesNotContain("<script>");
    }
}
