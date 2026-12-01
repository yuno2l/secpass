package com.example.secpass;

import static org.hamcrest.Matchers.hasLength;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PasswordController.class)
@Import(PasswordService.class)
class PasswordControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void generateReturnsRequestedLength() throws Exception {
        mvc.perform(get("/api/generate").param("length", "20"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.value", hasLength(20)));
    }

    @Test
    void generateRejectsInvalidLength() throws Exception {
        mvc.perform(get("/api/generate").param("length", "3"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void strengthReturnsScore() throws Exception {
        mvc.perform(post("/api/strength")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"value\":\"password\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.score").value(0))
            .andExpect(jsonPath("$.label").value("Very weak"));
    }

    @Test
    void strengthRejectsEmptyInput() throws Exception {
        mvc.perform(post("/api/strength")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"value\":\"\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void responsesCarrySecurityHeaders() throws Exception {
        mvc.perform(get("/api/generate"))
            .andExpect(header().string("X-Content-Type-Options", "nosniff"))
            .andExpect(header().string("X-Frame-Options", "DENY"))
            .andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(header().exists("Content-Security-Policy"))
            .andExpect(header().string("Cross-Origin-Embedder-Policy", "require-corp"))
            .andExpect(header().string("Cross-Origin-Opener-Policy", "same-origin"))
            .andExpect(header().string("Cross-Origin-Resource-Policy", "same-origin"));
    }

    @Test
    void cspDefinesDirectivesWithoutFallback() throws Exception {
        mvc.perform(get("/api/generate"))
            .andExpect(header().string("Content-Security-Policy",
                org.hamcrest.Matchers.allOf(
                    org.hamcrest.Matchers.containsString("frame-ancestors 'none'"),
                    org.hamcrest.Matchers.containsString("form-action 'self'"),
                    org.hamcrest.Matchers.containsString("base-uri 'self'"))));
    }
}
