package br.edu.ifto.web.dao;

import br.edu.ifto.web.config.ConnectionFactory;
import br.edu.ifto.web.model.Pedido;
import br.edu.ifto.web.model.PedidoItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PedidoDAO {

    private static final String SQL_PEDIDO =
            "INSERT INTO pedido (usuario_id, data_hora, total) VALUES (?, ?, ?) RETURNING id";
    private static final String SQL_ITEM =
            "INSERT INTO pedido_item (pedido_id, produto_id, quantidade, preco_unitario) VALUES (?, ?, ?, ?)";
    private static final String SQL_CONSULTA =
            "SELECT p.id, p.usuario_id, p.data_hora, p.total, "
            + "       i.id AS item_id, i.produto_id, pr.nome AS produto_nome, i.quantidade, i.preco_unitario "
            + "FROM pedido p "
            + "JOIN pedido_item i ON i.pedido_id = p.id "
            + "JOIN produto pr ON pr.id = i.produto_id ";

    /**
     * Grava o pedido e todos os itens em UMA transação JDBC.
     * Se qualquer INSERT falhar, executa rollback() e lança DAOException —
     * nada fica gravado e quem chamou pode preservar o carrinho.
     *
     * @return id gerado para o pedido
     */
    public int salvar(Pedido pedido) {
        if (pedido.getItens().isEmpty()) {
            throw new IllegalArgumentException("O pedido não possui itens.");
        }
        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int pedidoId;
                try (PreparedStatement ps = conn.prepareStatement(SQL_PEDIDO)) {
                    ps.setInt(1, pedido.getUsuarioId());
                    ps.setTimestamp(2, Timestamp.valueOf(pedido.getDataHora()));
                    ps.setBigDecimal(3, pedido.getTotal());
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        pedidoId = rs.getInt(1);
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(SQL_ITEM)) {
                    for (PedidoItem item : pedido.getItens()) {
                        ps.setInt(1, pedidoId);
                        ps.setInt(2, item.getProdutoId());
                        ps.setInt(3, item.getQuantidade());
                        ps.setBigDecimal(4, item.getPrecoUnitario());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                conn.commit();
                pedido.setId(pedidoId);
                return pedidoId;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao gravar o pedido. A transação foi desfeita (rollback).", e);
        }
    }

    /** Busca um pedido do usuário (garante que um usuário não veja pedido de outro). */
    public Optional<Pedido> buscarDoUsuario(int pedidoId, int usuarioId) {
        List<Pedido> lista = consultar(SQL_CONSULTA + "WHERE p.id = ? AND p.usuario_id = ? ORDER BY i.id",
                pedidoId, usuarioId);
        return lista.isEmpty() ? Optional.<Pedido>empty() : Optional.of(lista.get(0));
    }

    public List<Pedido> listarDoUsuario(int usuarioId) {
        return consultar(SQL_CONSULTA + "WHERE p.usuario_id = ? ORDER BY p.data_hora DESC, p.id DESC, i.id",
                usuarioId);
    }

    private List<Pedido> consultar(String sql, int... parametros) {
        Map<Integer, Pedido> pedidos = new LinkedHashMap<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) ps.setInt(i + 1, parametros[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    Pedido pedido = pedidos.get(id);
                    if (pedido == null) {
                        pedido = new Pedido();
                        pedido.setId(id);
                        pedido.setUsuarioId(rs.getInt("usuario_id"));
                        pedido.setDataHora(rs.getTimestamp("data_hora").toLocalDateTime());
                        pedidos.put(id, pedido);
                    }
                    PedidoItem item = new PedidoItem(rs.getInt("produto_id"), rs.getString("produto_nome"),
                            rs.getInt("quantidade"), rs.getBigDecimal("preco_unitario"));
                    item.setId(rs.getInt("item_id"));
                    item.setPedidoId(id);
                    pedido.adicionarItem(item);
                    pedido.setTotal(rs.getBigDecimal("total"));   // total gravado no banco
                }
            }
            return new ArrayList<>(pedidos.values());
        } catch (SQLException e) {
            throw new DAOException("Erro ao consultar pedidos.", e);
        }
    }
}
