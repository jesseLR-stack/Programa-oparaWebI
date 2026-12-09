package br.edu.ifto.web.servlet;

import br.edu.ifto.web.dao.DAOException;
import br.edu.ifto.web.dao.UsuarioDAO;
import br.edu.ifto.web.model.Usuario;
import br.edu.ifto.web.service.CarrinhoService;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // UTF-8 já configurado pelo EncodingFilter
        String email = request.getParameter("email");
        String senha = request.getParameter("senha");

        Optional<Usuario> usuario;
        try {
            usuario = usuarioDAO.autenticar(email, senha);   // consulta o PostgreSQL
        } catch (DAOException e) {
            log("Falha ao consultar o banco no login", e);
            erro(request, response, email, "Não foi possível acessar o banco de dados. Tente novamente.");
            return;
        }

        if (!usuario.isPresent()) {
            erro(request, response, email, "E-mail ou senha inválida.");
            return;
        }

        HttpSession session = request.getSession();
        // Evita fixação de sessão: gera um novo id após autenticar
        request.changeSessionId();
        session.setAttribute(CarrinhoService.ATRIBUTO_USUARIO, usuario.get());
        CarrinhoService.obter(session);   // cria o atributo "carrinho" vazio, se não existir
        response.sendRedirect(request.getContextPath() + "/");
    }

    private void erro(HttpServletRequest request, HttpServletResponse response, String email, String mensagem)
            throws ServletException, IOException {
        request.setAttribute("erro", mensagem);
        request.setAttribute("email", email);
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }
}
