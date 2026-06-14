package com.upiiz.plantillas.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Protege las rutas del administrador usando la variable de sesion "usuarioAutenticado".
 * - Si la peticion es a /api/** responde 401 (para que AJAX lo maneje).
 * - Si es una vista, redirige al login.
 */
public class AuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_KEY = "usuarioAutenticado";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        boolean autenticado = session != null && session.getAttribute(SESSION_KEY) != null;
        if (autenticado) {
            return true;
        }

        String uri = request.getRequestURI();
        if (uri.startsWith(request.getContextPath() + "/api/")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\":false,\"message\":\"Sesion no iniciada\"}");
        } else {
            response.sendRedirect(request.getContextPath() + "/login");
        }
        return false;
    }
}
