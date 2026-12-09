package br.edu.ifto.web.servlet;

import br.edu.ifto.web.model.Carrinho;
import br.edu.ifto.web.service.CarrinhoService;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** GET /checkout: mostra cliente, itens, subtotais e total antes da confirmação. */
@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Carrinho carrinho = CarrinhoService.obter(request.getSession());
        if (carrinho.isVazio()) {
            response.sendRedirect(request.getContextPath() + "/carrinho");
            return;
        }
        encaminhar(request, response, carrinho);
    }

    /** Também usado pelo PedidoServlet para reexibir o checkout com mensagem de erro. */
    static void encaminhar(HttpServletRequest request, HttpServletResponse response, Carrinho carrinho)
            throws ServletException, IOException {
        request.setAttribute("itens", carrinho.getItens());
        request.setAttribute("quantidadeTotal", carrinho.getQuantidadeTotal());
        request.setAttribute("valorTotal", carrinho.getValorTotal());
        request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
    }
}
