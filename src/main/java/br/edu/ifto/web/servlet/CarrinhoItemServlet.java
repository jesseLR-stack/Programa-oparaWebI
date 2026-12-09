package br.edu.ifto.web.servlet;

import br.edu.ifto.web.dao.ProdutoDAO;
import br.edu.ifto.web.model.Produto;
import br.edu.ifto.web.service.CarrinhoService;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;

@WebServlet("/carrinho/itens")
public class CarrinhoItemServlet extends HttpServlet {
    private final ProdutoDAO produtoDAO = new ProdutoDAO();

    /** POST /carrinho/itens (id): adiciona um produto ativo ao carrinho da sessão. */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Informe um id de produto válido.");
            return;
        }
        Optional<Produto> produto = produtoDAO.buscarAtivoPorId(id);
        if (!produto.isPresent()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Produto não encontrado.");
            return;
        }
        CarrinhoService.obter(request.getSession()).adicionar(produto.get());
        response.sendRedirect(request.getContextPath() + "/carrinho");
    }

    /** DELETE /carrinho/itens?id=N: remove o produto do carrinho. */
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            CarrinhoService.obter(request.getSession()).remover(id);
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Id inválido.");
        }
    }
}
