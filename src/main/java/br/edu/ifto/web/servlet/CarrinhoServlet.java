package br.edu.ifto.web.servlet;

import br.edu.ifto.web.model.Carrinho;
import br.edu.ifto.web.service.CarrinhoService;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/carrinho")
public class CarrinhoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Carrinho carrinho = CarrinhoService.obter(request.getSession());
        request.setAttribute("itens", carrinho.getItens());
        request.setAttribute("quantidadeTotal", carrinho.getQuantidadeTotal());
        request.setAttribute("valorTotal", carrinho.getValorTotal());
        request.getRequestDispatcher("/WEB-INF/views/carrinho.jsp").forward(request, response);
    }

    /** DELETE /carrinho: limpa o carrinho da sessão. */
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        CarrinhoService.obter(request.getSession()).limpar();
        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}
