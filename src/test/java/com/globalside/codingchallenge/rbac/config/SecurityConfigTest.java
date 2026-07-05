package com.globalside.codingchallenge.rbac.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.globalside.codingchallenge.rbac.db.model.ProductDbo;
import com.globalside.codingchallenge.rbac.model.ProductDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Sql("/test-data.sql")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class SecurityConfigTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String userAuth = Base64.getEncoder()
            .encodeToString("user:user123".getBytes(StandardCharsets.UTF_8));

    private String adminAuth = Base64.getEncoder()
            .encodeToString("admin:admin123".getBytes(StandardCharsets.UTF_8));

    private ProductDto productDto = new ProductDto("Lanyard", "A branded lanyard, perfect for attaching to your key.", 8.99, "EUR", "ACCESSORIES", " NONAME", "black");

    @Test
    void userCanGetProducts() throws Exception {
        mockMvc.perform(get("/products/getAllProducts")
                .header("Authorization", "Basic " + userAuth))
                .andExpect(status().isOk());
    }

    @Test
    void userCanGetProductById() throws Exception {
        mockMvc.perform(get("/products/getProductById/1")
                .header("Authorization", "Basic " + userAuth))
                .andExpect(status().isOk());
    }

    @Test
    void userCannotCreateProduct() throws Exception {
        mockMvc.perform(post("/products/createProduct")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto))
                .header("Authorization", "Basic " + userAuth))
                .andExpect(status().isForbidden());
    }

    @Test
    void userCannotUpdateProduct() throws Exception {
        mockMvc.perform(put("/products/updateProduct/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto))
                .header("Authorization", "Basic " + userAuth))
                .andExpect(status().isForbidden());
    }

    @Test
    void userCannotDeleteProduct() throws Exception {
        mockMvc.perform(delete("/products/deleteProductById/1")
                .header("Authorization", "Basic " + userAuth))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateProduct() throws Exception {
        mockMvc.perform(post("/products/createProduct")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto))
                .header("Authorization", "Basic " + adminAuth))
                .andExpect(status().isOk());
    }

    @Test
    void adminCanUpdateProduct() throws Exception {
        mockMvc.perform(put("/products/updateProduct/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto))
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Basic " + adminAuth))
                .andExpect(status().isOk());
    }

    @Test
    void adminCanDeleteProduct() throws Exception {
        mockMvc.perform(delete("/products/deleteProductById/1")
                .header("Authorization", "Basic " + adminAuth))
                .andExpect(status().isOk());
    }

    @Test
    void requestWithoutAuthenticationReturns401() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void forbiddenRequestReturnsCustomErrorMessage() throws Exception {
        mockMvc.perform(post("/products/createProduct")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto))
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Basic " + userAuth))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message")
                        .value("You do not have permission to access this resource."));
    }

    @Test
    void userCanNotGetProductsWrongAuth() throws Exception {
        mockMvc.perform(get("/products/getAllProducts")
                .header("Authorization", "Basic " + Base64.getEncoder()
                        .encodeToString("user:linda".getBytes(StandardCharsets.UTF_8))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminCanNotGetProductsWrongAuth() throws Exception {
        mockMvc.perform(get("/products/getAllProducts")
                .header("Authorization", "Basic " + Base64.getEncoder()
                        .encodeToString("admin:linda".getBytes(StandardCharsets.UTF_8))))
                .andExpect(status().isUnauthorized());
    }
}
