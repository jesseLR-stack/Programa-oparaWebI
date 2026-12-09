package br.edu.ifto.web.model;

import java.math.BigDecimal;

public class PedidoItem {
    private int id;
    private int pedidoId;
    private final int produtoId;
    private final String produtoNome;
    private final int quantidade;
    private final BigDecimal precoUnitario;

    public PedidoItem(int produtoId, String produtoNome, int quantidade, BigDecimal precoUnitario) {
        this.produtoId = produtoId;
        this.produtoNome = produtoNome;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPedidoId() { return pedidoId; }
    public void setPedidoId(int pedidoId) { this.pedidoId = pedidoId; }
    public int getProdutoId() { return produtoId; }
    public String getProdutoNome() { return produtoNome; }
    public int getQuantidade() { return quantidade; }
    public BigDecimal getPrecoUnitario() { return precoUnitario; }

    public BigDecimal getSubtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }
}
