package segundum.filters;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Inicialización si es necesaria
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String requestURI = httpRequest.getRequestURI();
        System.out.println("AuthFilter: " + requestURI);
        
        // Páginas públicas (sin necesidad de autenticación)
        boolean isPublicPage = requestURI.contains("login.xhtml") ||
                               requestURI.contains("registro.xhtml") ||
                               requestURI.contains("home.xhtml") ||
                               requestURI.contains("buscarProductos.xhtml") ||
                               requestURI.contains("/javax.faces.resource/");
        
        // Si es página pública, permitir siempre
        if (isPublicPage) {
            chain.doFilter(request, response);
            return;
        }
        
        // Para páginas protegidas, verificar si el usuario está logueado
        HttpSession session = httpRequest.getSession(false);
        boolean isLoggedIn = (session != null && session.getAttribute("usuario") != null);
        
        if (isLoggedIn) {
            // Permitir acceso
            chain.doFilter(request, response);
        } else {
            // Redirigir a login si no está autenticado
            System.out.println("AuthFilter redirigiendo a login desde: " + requestURI);
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login.xhtml");
        }
    }

    @Override
    public void destroy() {
        // Limpieza si es necesaria
    }
}
