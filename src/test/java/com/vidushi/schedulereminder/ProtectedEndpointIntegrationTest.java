
package com.vidushi.schedulereminder;

import com.vidushi.schedulereminder.Module.Role;
import com.vidushi.schedulereminder.Module.Subject;
import com.vidushi.schedulereminder.Module.User;
import com.vidushi.schedulereminder.Module.Reminder;
import com.vidushi.schedulereminder.Module.RepeatType;

import com.vidushi.schedulereminder.Repository.UserRepository;
import com.vidushi.schedulereminder.Repository.SubjectRepo;
import com.vidushi.schedulereminder.Repository.ReminderRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProtectedEndpointIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private JsonMapper jsonMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private SubjectRepo subjectRepo;
    @Autowired private ReminderRepository reminderRepo;

    private final String password = "StrongPass1!";

    private String uniqueEmail() {
        return UUID.randomUUID() + "@test.com";
    }

    private String registerUser(String email) throws Exception {
        String json = jsonMapper.writeValueAsString(
                new RegistrationRequest("Vidushi", email, password));

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        return email;
    }

    private String getToken(String email) throws Exception {
        String json = jsonMapper.writeValueAsString(
                new LoginRequest(email, password));

        String response = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return jsonMapper.readTree(response)
                .get("data").get("token").asText();
    }

    private String createUserAndGetToken() throws Exception {
        return getToken(registerUser(uniqueEmail()));
    }

    private String createAdminAndGetToken() throws Exception {
        String email = registerUser(uniqueEmail());

        User user = userRepository.findByEmail(email).orElseThrow();
        user.setRole(Role.ADMIN);
        userRepository.save(user);

        return getToken(email);
    }

    private Long createSubject(String token, String title) throws Exception {
        String json = jsonMapper.writeValueAsString(
                new SubjectRequest(title, "#FF0000"));

        String response = mockMvc.perform(post("/Subject")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return jsonMapper.readTree(response)
                .get("data").get("id").asLong();
    }

    private Long createReminder(
            String token, Long subjectId, String title
    ) throws Exception {

        ReminderRequest request = new ReminderRequest(
                title,
                "Test description",
                LocalDateTime.now().plusDays(2),
                RepeatType.ONCE,
                new SubjectReference(subjectId)
        );

        String response = mockMvc.perform(post("/Reminder")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return jsonMapper.readTree(response)
                .get("data").get("id").asLong();
    }

    // AUTHENTICATION AND ROLE AUTHORIZATION TESTS

    @Test
    void rejectAccessWithoutToken() throws Exception {
        mockMvc.perform(get("/Subject"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectAccessWithInvalidToken() throws Exception {
        mockMvc.perform(get("/Subject")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void allowAccessWithValidUserToken() throws Exception {
        String token = createUserAndGetToken();

        mockMvc.perform(get("/Subject")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void rejectAdminAccessWithoutToken() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectAdminAccessForNormalUser() throws Exception {
        String token = createUserAndGetToken();

        mockMvc.perform(get("/admin/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void allowAdminAccessWithAdminToken() throws Exception {
        String token = createAdminAndGetToken();

        mockMvc.perform(get("/admin/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    // SUBJECT OWNERSHIP TESTS

    @Test
    void userCanOnlyViewOwnSubjects() throws Exception {
        String tokenA = createUserAndGetToken();
        String tokenB = createUserAndGetToken();

        createSubject(tokenA, "User A Subject");
        createSubject(tokenB, "User B Subject");

        mockMvc.perform(get("/Subject")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].title").value("User A Subject"));
    }

    @Test
    void userCannotEditAnotherUsersSubject() throws Exception {
        String tokenA = createUserAndGetToken();
        String tokenB = createUserAndGetToken();

        Long subjectId = createSubject(tokenA, "Original Title");

        String json = jsonMapper.writeValueAsString(
                new SubjectRequest("Hacked Title", "#000000"));

        mockMvc.perform(put("/Subject/" + subjectId)
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound());

        Subject unchanged = subjectRepo.findById(subjectId).orElseThrow();
        assertEquals("Original Title", unchanged.getTitle());
    }

    @Test
    void userCannotDeleteAnotherUsersSubject() throws Exception {
        String tokenA = createUserAndGetToken();
        String tokenB = createUserAndGetToken();

        Long subjectId = createSubject(tokenA, "User A Subject");

        mockMvc.perform(delete("/Subject/" + subjectId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        assertTrue(subjectRepo.findById(subjectId).isPresent());
    }

    @Test
    void deleteAllOnlyDeletesOwnSubjects() throws Exception {
        String tokenA = createUserAndGetToken();
        String tokenB = createUserAndGetToken();

        Long subjectA = createSubject(tokenA, "A Subject");
        Long subjectB = createSubject(tokenB, "B Subject");

        mockMvc.perform(delete("/Subject/all")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());

        assertFalse(subjectRepo.findById(subjectA).isPresent());
        assertTrue(subjectRepo.findById(subjectB).isPresent());
    }

    // REMINDER OWNERSHIP TESTS

    @Test
    void userCanOnlyViewOwnReminders() throws Exception {
        String tokenA = createUserAndGetToken();
        String tokenB = createUserAndGetToken();

        Long subjectA = createSubject(tokenA, "Subject A");
        Long subjectB = createSubject(tokenB, "Subject B");

        createReminder(tokenA, subjectA, "Reminder A");
        createReminder(tokenB, subjectB, "Reminder B");

        mockMvc.perform(get("/Reminder")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].title").value("Reminder A"));
    }

    @Test
    void userCannotViewAnotherUsersReminder() throws Exception {
        String tokenA = createUserAndGetToken();
        String tokenB = createUserAndGetToken();

        Long subjectA = createSubject(tokenA, "Subject A");
        Long reminderId = createReminder(tokenA, subjectA, "Reminder A");

        mockMvc.perform(get("/Reminder/" + reminderId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());
    }

    @Test
    void userCannotEditAnotherUsersReminder() throws Exception {
        String tokenA = createUserAndGetToken();
        String tokenB = createUserAndGetToken();

        Long subjectA = createSubject(tokenA, "Subject A");
        Long subjectB = createSubject(tokenB, "Subject B");

        Long reminderId = createReminder(tokenA, subjectA, "Original Reminder");

        ReminderRequest request = new ReminderRequest(
                "Hacked Reminder",
                "Changed description",
                LocalDateTime.now().plusDays(3),
                RepeatType.ONCE,
                new SubjectReference(subjectB)
        );

        mockMvc.perform(put("/Reminder/" + reminderId)
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());

        Reminder unchanged = reminderRepo.findById(reminderId).orElseThrow();
        assertEquals("Original Reminder", unchanged.getTitle());
    }

    @Test
    void userCannotDeleteAnotherUsersReminder() throws Exception {
        String tokenA = createUserAndGetToken();
        String tokenB = createUserAndGetToken();

        Long subjectA = createSubject(tokenA, "Subject A");
        Long reminderId = createReminder(tokenA, subjectA, "Reminder A");

        mockMvc.perform(delete("/Reminder/" + reminderId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound());

        assertTrue(reminderRepo.findById(reminderId).isPresent());
    }

    @Test
    void userCanDeleteOwnReminder() throws Exception {
        String token = createUserAndGetToken();

        Long subjectId = createSubject(token, "Subject A");
        Long reminderId = createReminder(token, subjectId, "Reminder A");

        mockMvc.perform(delete("/Reminder/" + reminderId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        assertFalse(reminderRepo.findById(reminderId).isPresent());
    }

    @Test
    void deleteAllOnlyDeletesOwnReminders() throws Exception {
        String tokenA = createUserAndGetToken();
        String tokenB = createUserAndGetToken();

        Long subjectA = createSubject(tokenA, "Subject A");
        Long subjectB = createSubject(tokenB, "Subject B");

        Long reminderA = createReminder(tokenA, subjectA, "Reminder A");
        Long reminderB = createReminder(tokenB, subjectB, "Reminder B");

        mockMvc.perform(delete("/Reminder/all")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());

        assertFalse(reminderRepo.findById(reminderA).isPresent());
        assertTrue(reminderRepo.findById(reminderB).isPresent());
    }

    // REQUEST RECORDS

    record RegistrationRequest(String name, String email, String password) {}
    record LoginRequest(String email, String password) {}
    record SubjectRequest(String title, String color) {}

    record SubjectReference(Long id) {}

    record ReminderRequest(
            String title,
            String description,
            LocalDateTime deadline,
            RepeatType repeatType,
            SubjectReference subject
    ) {}
}
