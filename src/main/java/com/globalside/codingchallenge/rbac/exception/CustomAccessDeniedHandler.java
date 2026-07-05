package com.globalside.codingchallenge.rbac.exception;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;


/**
 * Diese Klasse wird aufgerufen, wenn ein authentifizierter Benutzer
 * keine Berechtigung für einen Endpunkt besitzt.
 * In diesem Fall wird eine HTTP-403-Fehlermeldung als JSON zurückgegeben.
 */
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException)
            throws IOException, ServletException {

        // HTTP-Status 403 setzen.
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        // Antwort als JSON kennzeichnen.
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        response.getWriter().write("""
                {
                    "status":403,
                    "error":"Forbidden",
                    "message":"You do not have permission to access this resource."
                }
                """);
    }
}
