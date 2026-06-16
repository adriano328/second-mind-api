package com.group.secondmind;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiFlowIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void completesMobileAuthenticationAndTaskFlow() throws Exception {
        MvcResult registration = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Lucas Teste",
                                  "email": "lucas.api@example.com",
                                  "password": "senha-segura-123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value("lucas.api@example.com"))
                .andReturn();

        String responseBody = registration.getResponse().getContentAsString();
        String accessToken = JsonPath.read(responseBody, "$.accessToken");
        String refreshToken = JsonPath.read(responseBody, "$.refreshToken");

        MvcResult projectResult = mockMvc.perform(post("/api/v1/projects")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "App Mobile",
                                  "description": "Entrega principal do produto",
                                  "color": "#2563EB",
                                  "deadline": "%s"
                                }
                                """.formatted(LocalDate.now().plusDays(30))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("App Mobile"))
                .andReturn();

        Integer projectId = JsonPath.read(projectResult.getResponse().getContentAsString(), "$.id");

        MvcResult taskResult = mockMvc.perform(post("/api/v1/tasks")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Preparar prototipo",
                                  "description": "Fechar o fluxo principal do aplicativo",
                                  "category": "WORK",
                                  "priority": "HIGH",
                                  "dueDate": "%s",
                                  "dueTime": "16:30",
                                  "projectId": %d,
                                  "focusEnabled": true
                                }
                                """.formatted(LocalDate.now(), projectId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Preparar prototipo"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andExpect(jsonPath("$.projectId").value(projectId))
                .andReturn();

        Integer taskId = JsonPath.read(taskResult.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post("/api/v1/tasks")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Tarefa avulsa",
                                  "description": "Nao pertence ao projeto",
                                  "category": "PERSONAL",
                                  "priority": "LOW",
                                  "dueDate": "%s",
                                  "focusEnabled": false
                                }
                """.formatted(LocalDate.now())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").isEmpty());

        mockMvc.perform(get("/api/v1/tasks")
                        .header("Authorization", "Bearer " + accessToken)
                .queryParam("filter", "today"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/v1/tasks")
                        .header("Authorization", "Bearer " + accessToken)
                        .queryParam("filter", "today")
                        .queryParam("projectId", projectId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(taskId));

        mockMvc.perform(get("/api/v1/projects/{projectId}/tasks", projectId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(taskId));

        MvcResult alarmResult = mockMvc.perform(post("/api/v1/tasks/{taskId}/alarms", taskId)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Avisar tarefa",
                                  "type": "TASK_DUE",
                                  "scheduledAt": "%sT09:00:00",
                                  "timezone": "America/Cuiaba",
                                  "sound": "default",
                                  "vibrate": true,
                                  "snoozeMinutes": 10,
                                  "maxSnoozes": 3
                                }
                                """.formatted(LocalDate.now().plusDays(1))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Avisar tarefa"))
                .andExpect(jsonPath("$.linkedTaskId").value(taskId))
                .andExpect(jsonPath("$.nextFireAt").isNotEmpty())
                .andReturn();

        Integer alarmId = JsonPath.read(alarmResult.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/v1/tasks/{taskId}/alarms", taskId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(alarmId));

        mockMvc.perform(get("/api/v1/alarms")
                        .header("Authorization", "Bearer " + accessToken)
                        .queryParam("enabled", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(alarmId));

        mockMvc.perform(post("/api/v1/alarms/{alarmId}/triggered", alarmId)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"deviceId": "test-device"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("TRIGGERED"));

        mockMvc.perform(post("/api/v1/alarms/{alarmId}/snooze", alarmId)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"minutes": 5, "deviceId": "test-device"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.snoozeCount").value(1))
                .andExpect(jsonPath("$.nextFireAt").isNotEmpty());

        mockMvc.perform(post("/api/v1/alarms/{alarmId}/dismiss", alarmId)
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"deviceId": "test-device"}
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false))
                .andExpect(jsonPath("$.nextFireAt").isEmpty());

        mockMvc.perform(get("/api/v1/alarms/{alarmId}/occurrences", alarmId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        mockMvc.perform(post("/api/v1/focus-sessions")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"taskId": %d, "plannedMinutes": 25}
                                """.formatted(taskId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("RUNNING"));

        mockMvc.perform(get("/api/v1/dashboard")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.pendingTasks").value(2))
                .andExpect(jsonPath("$.priorities[*].title", hasItem("Preparar prototipo")));

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"refreshToken": "%s"}
                                """.formatted(refreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());
    }

    @Test
    void rejectsProtectedEndpointWithoutJwt() throws Exception {
        mockMvc.perform(get("/api/v1/dashboard"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void reportsMalformedJsonAsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_JSON"));
    }
}
