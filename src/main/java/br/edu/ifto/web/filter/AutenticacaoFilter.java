package br.edu.ifto.web.filter;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Controle de acesso centralizado. No web.xml ele é mapeado somente para
 * /produtos, /carrinho, /carrinho/*, /checkout e /pedidos.
 * "/", "/login" e "/assets/*" não passam por ele e continuam públicos.
 */
public class AutenticacaoFilter implements Filter {

    @Override
    public void init(FilterConfig config) { }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        // Obtém a sessão SEM criar uma nova
        HttpSession session = req.getSession(false);
        boolean autenticado = session != null && session.getAttribute("usuarioLogado") != null;

        if (autenticado) {
            // Páginas protegidas não ficam em cache (botão "voltar" após o logout)
            resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            resp.setHeader("Pragma", "no-cache");
            resp.setDateHeader("Expires", 0);
            chain.doFilter(request, response);
        } else {
            resp.sendRedirect(req.getContextPath() + "/login");
        }
    }

    @Override
    public void destroy() { }
}
