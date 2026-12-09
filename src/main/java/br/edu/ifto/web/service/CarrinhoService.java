package br.edu.ifto.web.service;

import br.edu.ifto.web.model.Carrinho;
import javax.servlet.http.HttpSession;

/**
 * O carrinho fica na HttpSession, no atributo "carrinho".
 * Todas as rotas do carrinho são protegidas pelo AutenticacaoFilter,
 * então sempre existe um usuário logado quando este serviço é usado.
 */
public final class CarrinhoService {
    public static final String ATRIBUTO_CARRINHO = "carrinho";
    public static final String ATRIBUTO_USUARIO = "usuarioLogado";

    private CarrinhoService() { }

    /** Retorna o carrinho da sessão, criando um vazio se ainda não existir. */
    public static Carrinho obter(HttpSession session) {
        synchronized (session.getId().intern()) {
            Carrinho carrinho = (Carrinho) session.getAttribute(ATRIBUTO_CARRINHO);
            if (carrinho == null) {
                carrinho = new Carrinho();
                session.setAttribute(ATRIBUTO_CARRINHO, carrinho);
            }
            return carrinho;
        }
    }
}
