package br.edu.ifto.web.servlet;

import br.edu.ifto.web.dao.DAOException;
import br.edu.ifto.web.dao.PedidoDAO;
import br.edu.ifto.web.model.Carrinho;
import br.edu.ifto.web.model.Pedido;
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

/**
 * POST /pedidos: confirma a compra (pedido + itens em uma transação).
 * GET  /pedidos: confirmação (?confirmado=N) e histórico de pedidos do usuário.
 */
@WebServlet("/pedidos")
public class PedidoServlet extends HttpServlet {
    private final PedidoDAO pedidoDAO = new PedidoDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);   // o filtro garante que existe
        Usuario usuario = (Usuario) session.getAttribute(CarrinhoService.ATRIBUTO_USUARIO);
        Carrinho carrinho = CarrinhoService.obter(session);

        // Bloqueia o carrinho durante a gravação: evita pedido duplicado por duplo clique
        synchronized (carrinho) {
            if (carrinho.isVazio()) {
                response.sendRedirect(request.getContextPath() + "/carrinho");
                return;
            }
            Pedido pedido = Pedido.criar(usuario, carrinho);
            try {
                int id = pedidoDAO.salvar(pedido);   // commit ou rollback dentro do DAO
                carrinho.limpar();                   // somente após o sucesso
                response.sendRedirect(request.getContextPath() + "/pedidos?confirmado=" + id);
            } catch (DAOException e) {
                // rollback já executado: nada gravado e o carrinho é preservado
                log("Falha ao gravar o pedido", e);
                request.setAttribute("erro",
                        "Não foi possível confirmar o pedido. Nenhum dado foi gravado e seu carrinho foi mantido.");
                CheckoutServlet.encaminhar(request, response, carrinho);
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Usuario usuario = (Usuario) request.getSession(false).getAttribute(CarrinhoService.ATRIBUTO_USUARIO);

        String confirmado = request.getParameter("confirmado");
        if (confirmado != null) {
            try {
                Optional<Pedido> pedido = pedidoDAO.buscarDoUsuario(Integer.parseInt(confirmado), usuario.getId());
                if (pedido.isPresent()) request.setAttribute("pedidoConfirmado", pedido.get());
            } catch (NumberFormatException ignorado) {
                // parâmetro inválido: apenas mostra o histórico
            }
        }
        request.setAttribute("pedidos", pedidoDAO.listarDoUsuario(usuario.getId()));
        request.getRequestDispatcher("/WEB-INF/views/pedidos.jsp").forward(request, response);
    }
}
