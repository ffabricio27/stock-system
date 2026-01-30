
package com.bigoutlet.stocksystem.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class ApiKeyFiltro extends OncePerRequestFilter {
    
    // aca brindamos esta contraseña
    private static final String API_KEY_SECRET = "BigOutlet-Secret-2026";
    private static final String API_KEY_HEADER = "X-API-KEY";

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        
        String path = request.getRequestURI();
        
        if (path.startsWith("/swagger-ui") || 
            path.startsWith("/v3/api-docs") || 
            path.startsWith("/api-docs") ||       
            path.startsWith("/docs") ||         
            path.startsWith("/swagger-resources") ||
            path.startsWith("/webjars") ||
            path.startsWith("/error") ||
            path.startsWith("/favicon.ico")) {  
            
            filterChain.doFilter(request, response);
            return;
        }

        
        String requestApiKey = request.getHeader(API_KEY_HEADER);

        if (API_KEY_SECRET.equals(requestApiKey)) {
            filterChain.doFilter(request, response);
        } else {
            System.out.println("⛔ BLOQUEADO por seguridad: " + path);
            
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("❌ ACCESO DENEGADO: Falta la API Key.");
        }
    }
    
}
