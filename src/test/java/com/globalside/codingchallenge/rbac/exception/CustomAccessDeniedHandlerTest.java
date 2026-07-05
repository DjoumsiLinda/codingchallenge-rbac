package com.globalside.codingchallenge.rbac.exception;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CustomAccessDeniedHandlerTest {

    @Test
    void shouldReturn403AndJsonMessage() throws Exception {

        CustomAccessDeniedHandler handler = new CustomAccessDeniedHandler();

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.handle(
                request,
                response,
                new AccessDeniedException("Access denied")
        );

        assertEquals(HttpServletResponse.SC_FORBIDDEN, response.getStatus());
        assertTrue(response.getContentAsString().contains("Forbidden"));
        assertTrue(response.getContentAsString()
                .contains("You do not have permission to access this resource."));
    }
}
