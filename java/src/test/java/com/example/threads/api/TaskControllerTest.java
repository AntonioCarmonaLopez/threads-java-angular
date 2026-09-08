package com.example.threads.api;

import com.example.threads.task.TaskStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@org.springframework.boot.test.context.SpringBootTest
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsTaskAndReturnsLocation() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"demo\",\"durationMs\":0}"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isCreated())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header().string("Location",
                        org.hamcrest.Matchers.startsWith("/api/tasks/")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.status")
                        .value(org.hamcrest.Matchers.isOneOf(TaskStatus.QUEUED.name(), TaskStatus.RUNNING.name(),
                                TaskStatus.COMPLETED.name())));
    }

    @Test
    void returnsTasksCreatedEarlier() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"persisted\",\"durationMs\":1000}"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isCreated());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/tasks"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$[?(@.name == 'persisted')]")
                        .isNotEmpty());
    }

        @Test
        void clearsFinishedTaskHistory() throws Exception {
                mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/tasks"))
                                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isNoContent());
        }

    @Test
    void rejectsInvalidTask() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"durationMs\":-1}"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isBadRequest())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.status").value(400));
    }

        @Test
        void rejectsTaskNameLongerThanEightyCharacters() throws Exception {
                String longName = "x".repeat(81);

                mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/tasks")
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content("{\"name\":\"" + longName + "\",\"durationMs\":0}"))
                                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isBadRequest())
                                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.error")
                                                .value("Bad Request"));
        }

        @Test
        void allowsAngularDevelopmentOrigin() throws Exception {
                mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options("/api/tasks")
                                                .header("Origin", "http://localhost:33525")
                                                .header("Access-Control-Request-Method", "DELETE"))
                                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
                                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                                                .string("Access-Control-Allow-Origin", "http://localhost:33525"))
                                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                                                .string("Access-Control-Allow-Methods", org.hamcrest.Matchers.containsString("DELETE")));
        }

                    @Test
                    void returnsThreadPoolStatus() throws Exception {
                        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/threads"))
                                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isOk())
                                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                                        .string("X-Content-Type-Options", "nosniff"))
                                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                                        .string("X-Frame-Options", "DENY"))
                                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header()
                                        .string("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'"))
                                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.activeVirtualThreads")
                                        .isNumber())
                                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.executionStatus")
                                        .value(org.hamcrest.Matchers.isOneOf("IDLE", "WAITING", "RUNNING")));
                    }
}
