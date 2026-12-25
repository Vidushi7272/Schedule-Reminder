
package com.vidushi.schedulereminder;

import tools.jackson.databind.json.JsonMapper;
import com.vidushi.schedulereminder.Repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private UserRepository userRepository;

    private final String password = "StrongPass1!";

    private String uniqueEmail() {
        return UUID.randomUUID() + "@test.com";
    }

    private String registrationJson(String name, String email, String password)
            throws Exception {
        return jsonMapper.writeValueAsString(
                new RegistrationRequest(name, email, password)
        );
    }

    private String loginJson(String email, String password)
            throws Exception {
        return jsonMapper.writeValueAsString(
                new LoginRequest(email, password)
        );
    }

    @Test
    void registerSuccessfully() throws Exception {
        String email = uniqueEmail();

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson("Vidushi", email, password)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));

        var user = userRepository.findByEmail(email).orElseThrow();

        assert userRepository.existsByEmail(email);
        assert !user.getPassword().equals(password);
    }

    @Test
    void rejectDuplicateRegistration() throws Exception {
        String email = uniqueEmail();
        String request = registrationJson("Vidushi", email, password);

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request));

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectInvalidRegistration() throws Exception {
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(
                                "Vi", "invalid-email", "weak"
                        )))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors").exists());
    }

    @Test
    void loginSuccessfully() throws Exception {
        String email = uniqueEmail();

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registrationJson("Vidushi", email, password)));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(email, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.role").value("USER"));
    }

    @Test
    void rejectIncorrectPassword() throws Exception {
        String email = uniqueEmail();

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registrationJson("Vidushi", email, password)));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(email, "WrongPass1!")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectUnknownEmail() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(uniqueEmail(), password)))
                .andExpect(status().isUnauthorized());
    }

    record RegistrationRequest(String name, String email, String password) {}

    record LoginRequest(String email, String password) {}
}
