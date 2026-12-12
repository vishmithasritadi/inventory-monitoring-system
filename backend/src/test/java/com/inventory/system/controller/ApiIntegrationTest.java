package com.inventory.system.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.system.dto.*;
import com.inventory.system.entity.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullInventoryFlow_AuthProductCrudStockInOutAndReports() throws Exception {
        // 1. Register admin user
        RegisterRequest register = new RegisterRequest();
        register.setFullName("Admin Tester");
        register.setUsername("intadmin");
        register.setEmail("intadmin@test.local");
        register.setPassword("Password123!");
        register.setRole(Role.ROLE_ADMIN);

        MvcResult regResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(register)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        JsonNode regJson = objectMapper.readTree(regResult.getResponse().getContentAsString());
        String adminToken = regJson.get("token").asText();

        // 2. Create Category
        CategoryRequest catReq = new CategoryRequest();
        catReq.setName("Test Hardware");
        catReq.setDescription("Integration test hardware");

        MvcResult catRes = mockMvc.perform(post("/api/categories")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(catReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Hardware"))
                .andReturn();

        long categoryId = objectMapper.readTree(catRes.getResponse().getContentAsString()).get("id").asLong();

        // 3. Create Product
        ProductRequest prodReq = new ProductRequest();
        prodReq.setProductCode("INT-001");
        prodReq.setName("Test Server Rack");
        prodReq.setDescription("42U Rack");
        prodReq.setPrice(new BigDecimal("950.00"));
        prodReq.setQuantity(10);
        prodReq.setLowStockThreshold(5);
        prodReq.setCategoryId(categoryId);

        MvcResult prodRes = mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(prodReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productCode").value("INT-001"))
                .andReturn();

        long productId = objectMapper.readTree(prodRes.getResponse().getContentAsString()).get("id").asLong();

        // 4. Stock IN (+5 -> 15)
        StockTransactionRequest inReq = new StockTransactionRequest();
        inReq.setProductId(productId);
        inReq.setQuantity(5);
        inReq.setNotes("Restock");

        mockMvc.perform(post("/api/inventory/in")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.newQuantity").value(15));

        // 5. Stock OUT (-12 -> 3, triggers LOW_STOCK)
        StockTransactionRequest outReq = new StockTransactionRequest();
        outReq.setProductId(productId);
        outReq.setQuantity(12);
        outReq.setNotes("Client order");

        mockMvc.perform(post("/api/inventory/out")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(outReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.newQuantity").value(3));

        // 6. Prevent negative stock (-10 from 3 -> 400 Bad Request)
        StockTransactionRequest invalidOut = new StockTransactionRequest();
        invalidOut.setProductId(productId);
        invalidOut.setQuantity(10);
        invalidOut.setNotes("Overdraw");

        mockMvc.perform(post("/api/inventory/out")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidOut)))
                .andExpect(status().isBadRequest());

        // 7. Verify Dashboard and Reports
        mockMvc.perform(get("/api/dashboard/summary")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProducts").value(1))
                .andExpect(jsonPath("$.totalAvailableStock").value(3))
                .andExpect(jsonPath("$.lowStockCount").value(1));

        mockMvc.perform(get("/api/reports/summary")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncomingUnits").value(5))
                .andExpect(jsonPath("$.totalOutgoingUnits").value(12));
    }
}
