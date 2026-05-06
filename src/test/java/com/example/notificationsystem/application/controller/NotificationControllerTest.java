package com.example.notificationsystem.application.controller;

import com.example.notificationsystem.application.domain.model.CategoryOption;
import com.example.notificationsystem.application.domain.enums.Category;
import com.example.notificationsystem.application.service.NotificationService;
import com.example.notificationsystem.application.domain.model.NotificationSummary;
import com.example.notificationsystem.application.domain.enums.NotificationChannel;
import com.example.notificationsystem.application.domain.model.NotificationLog;
import com.example.notificationsystem.application.port.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationService notificationService;

    @MockBean
    private CategoryRepository categoryRepository;

    @Test
    void returns202WhenRequestIsValid() throws Exception {
        when(notificationService.send(any(), anyString()))
                .thenReturn(new NotificationSummary(2, 3, 3, 0));

        mockMvc.perform(post("/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"category": "SPORTS", "message": "Game on!"}
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.subscriberCount").value(2))
                .andExpect(jsonPath("$.successfulDeliveries").value(3));
    }

    @Test
    void returns400WhenCategoryIsMissing() throws Exception {
        mockMvc.perform(post("/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message": "Game on!"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returns400WhenMessageIsBlank() throws Exception {
        mockMvc.perform(post("/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"category": "SPORTS", "message": ""}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returns400WhenCategoryIsInvalid() throws Exception {
        mockMvc.perform(post("/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"category": "INVALID", "message": "Hello"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsLogsWithPaginationDefaults() throws Exception {
        when(notificationService.history(0, 20))
                .thenReturn(List.of(new NotificationLog("req-1", 1L,
                        "Alice", Category.SPORTS, NotificationChannel.EMAIL,
                        "Hello", Instant.parse("2026-05-04T12:00:00Z"),
                        true, null)));

        mockMvc.perform(get("/logs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].requestId").value("req-1"))
                .andExpect(jsonPath("$[0].userId").value(1))
                .andExpect(jsonPath("$[0].userName").value("Alice"))
                .andExpect(jsonPath("$[0].success").value(true));
    }

    @Test
    void returnsLogsWithExplicitPagination() throws Exception {
        when(notificationService.history(1, 5)).thenReturn(List.of());

        mockMvc.perform(get("/logs").param("page", "1").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void returnsCategories() throws Exception {
        when(categoryRepository.findAll())
                .thenReturn(List.of(
                        new CategoryOption("FINANCE", "Finance"),
                        new CategoryOption("SPORTS", "Sports")
                ));

        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("FINANCE"))
                .andExpect(jsonPath("$[0].name").value("Finance"))
                .andExpect(jsonPath("$[1].code").value("SPORTS"));
    }
}
