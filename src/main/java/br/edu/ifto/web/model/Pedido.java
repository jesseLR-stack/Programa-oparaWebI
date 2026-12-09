package br.edu.ifto.web.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Pedido {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int id;
    private int usuarioId;
    private LocalDateTime dataHora;
    private BigDecimal total = BigDecimal.ZERO;
    private final List<PedidoItem> itens = new ArrayList<>();

    /** Monta o pedido a partir do usuário autenticado e do carrinho da sessão. */
    public static Pedido criar(Usuario usuario, Carrinho carrinho) {
        Pedido pedido = new Pedido();
        pedido.setUsuarioId(usuario.getId());
        pedido.setDataHora(LocalDateTime.now());
        for (ItemCarrinho item : carrinho.getItens()) {
            pedido.adicionarItem(new PedidoItem(item.getProduto().getId(), item.getProduto().getNome(),
                    item.getQuantidade(), item.getProduto().getPreco()));
        }
        return pedido;
    }

    public void adicionarItem(PedidoItem item) {
        itens.add(item);
        total = total.add(item.getSubtotal());
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public List<PedidoItem> getItens() { return itens; }

    public String getDataHoraFormatada() {
        return dataHora == null ? "" : dataHora.format(FORMATO);
    }
}
