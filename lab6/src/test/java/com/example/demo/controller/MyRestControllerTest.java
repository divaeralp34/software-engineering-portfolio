package com.example.demo.controller;

import com.example.demo.service.ValidationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(MyRestController.class)
@Import(ValidationService.class)
class MyRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void rootEndpointReturnsGoodDay() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string("Good day!"));
    }

    @Test
    void emailEndpointReturnsValidMessage() throws Exception {
        mockMvc.perform(post("/email-address-valid")
                        .param("email", "alan@ias.edu")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(content().string(
                        "Email check: alan@ias.edu is Valid email address."));
    }

    @Test
    void passwordEndpointReturnsStrongForStrongPassword() throws Exception {
        mockMvc.perform(post("/password-quality")
                        .param("password", "Example@12345")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(content().string("Password quality: Strong"));
    }

    @Test
    void sayHiBackEchoesData() throws Exception {
        mockMvc.perform(post("/say-hi-back")
                        .param("data", "Hi_there")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(content().string("Echo: Hi_there"));
    }

    @Test
    void emailEndpointReturnsInvalidMessage() throws Exception {
        mockMvc.perform(post("/email-address-valid")
                        .param("email", "alan@iasedu")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(content().string(
                        "Email check: alan@iasedu is Invalid email address."));
    }

    @Test
    void passwordEndpointReturnsWeakForShortPassword() throws Exception {
        mockMvc.perform(post("/password-quality")
                        .param("password", "abc")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(content().string("Password quality: Weak"));
    }
}
