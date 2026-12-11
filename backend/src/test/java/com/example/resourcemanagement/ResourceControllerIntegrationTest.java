package com.example.resourcemanagement;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.resourcemanagement.dto.ResourceRequest;
import com.example.resourcemanagement.model.Resource;
import com.example.resourcemanagement.model.ResourceStatus;
import com.example.resourcemanagement.service.ResourceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
class ResourceControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ResourceService resourceService;

    @Test
    void shouldFilterResourcesByKeywordAndStatus() throws Exception {
        mockMvc.perform(get("/api/resources")
                        .param("keyword", "DEV-001")
                        .param("status", "AVAILABLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].code").value("DEV-001"))
                .andExpect(jsonPath("$.content[0].name").value("ThinkPad X1 Carbon"));
    }

    @Test
    void shouldCreateResource() throws Exception {
        ResourceRequest request = request("LAB-100");

        mockMvc.perform(post("/api/resources")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.code").value("LAB-100"))
                .andExpect(jsonPath("$.name").value("兼容性测试资源"))
                .andExpect(jsonPath("$.createdAt").isNotEmpty());
    }

    @Test
    void shouldRejectDuplicateCode() throws Exception {
        mockMvc.perform(post("/api/resources")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request("DEV-001"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("已存在")));
    }

    @Test
    void shouldUpdateResource() throws Exception {
        Resource existing = resourceService.create(request("LAB-101"));
        ResourceRequest request = request("LAB-101");
        request.setName("更新后的测试资源");
        request.setStatus(ResourceStatus.IN_USE);

        mockMvc.perform(put("/api/resources/{id}", existing.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("更新后的测试资源"))
                .andExpect(jsonPath("$.status").value("IN_USE"));
    }

    @Test
    void shouldDeleteResource() throws Exception {
        Resource existing = resourceService.create(request("LAB-102"));

        mockMvc.perform(delete("/api/resources/{id}", existing.getId()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/resources/{id}", existing.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnStatistics() throws Exception {
        mockMvc.perform(get("/api/resources/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalResources").value(8))
                .andExpect(jsonPath("$.totalQuantity").value(greaterThan(0)))
                .andExpect(jsonPath("$.availableCount").value(3))
                .andExpect(jsonPath("$.categories.length()").value(5));
    }

    private ResourceRequest request(String code) {
        ResourceRequest request = new ResourceRequest();
        request.setCode(code);
        request.setName("兼容性测试资源");
        request.setCategory("测试设备");
        request.setQuantity(2);
        request.setStatus(ResourceStatus.AVAILABLE);
        request.setOwner("测试负责人");
        request.setLocation("测试实验室");
        request.setDescription("集成测试数据");
        return request;
    }
}
