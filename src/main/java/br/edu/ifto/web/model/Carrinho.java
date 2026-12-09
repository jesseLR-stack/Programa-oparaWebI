package br.edu.ifto.web.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Carrinho de compras mantido na HttpSession (atributo "carrinho").
 * Os métodos são synchronized porque a mesma sessão pode receber
 * requisições simultâneas (várias abas, duplo clique).
 */
public class Carrinho implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<ItemCarrinho> itens = new ArrayList<>();

    /** Cópia da lista, para iteração segura nas JSPs. */
    public synchronized List<ItemCarrinho> getItens() { return new ArrayList<>(itens); }

    public void adicionar(Produto produto) {
        adicionar(produto, 1);
    }

    public synchronized void adicionar(Produto produto, int quantidade) {
        for (ItemCarrinho item : itens) {
            if (item.getProduto().getId() == produto.getId()) {
                item.incrementar(quantidade);
                return;
            }
        }
        itens.add(new ItemCarrinho(produto, quantidade));
    }

    public synchronized boolean isVazio() { return itens.isEmpty(); }

    public synchronized void remover(int id) {
        itens.removeIf(item -> item.getProduto().getId() == id);
    }

    public synchronized void limpar() { itens.clear(); }

    public synchronized int getQuantidadeTotal() {
        return itens.stream().mapToInt(ItemCarrinho::getQuantidade).sum();
    }

    public synchronized BigDecimal getValorTotal() {
        return itens.stream().map(ItemCarrinho::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
