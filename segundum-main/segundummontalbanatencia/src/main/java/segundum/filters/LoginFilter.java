package segundum.filters;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Filter to protect pages that require authentication.
 * Note: buscarProductos.xhtml is now PUBLIC (handled by AuthFilter)
 */
@WebFilter(urlPatterns = {"/producto/detalle.xhtml", "/editarProducto.xhtml", "/crearProducto.xhtml", "/misProductos.xhtml"})
public class LoginFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        boolean logged = session != null && session.getAttribute("usuario") != null;

        if (!logged) {
            String context = req.getContextPath();
            resp.sendRedirect(context + "/login.xhtml");
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
