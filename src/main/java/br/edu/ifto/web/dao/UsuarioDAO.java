package br.edu.ifto.web.dao;

import br.edu.ifto.web.config.ConnectionFactory;
import br.edu.ifto.web.model.Usuario;
import br.edu.ifto.web.util.SenhaUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UsuarioDAO {

    /**
     * Consulta o banco: e-mail (sem diferenciar maiúsculas), hash da senha
     * e somente usuários ativos.
     */
    public Optional<Usuario> autenticar(String email, String senha) {
        if (email == null || senha == null || email.trim().isEmpty()) return Optional.empty();
        String sql = "SELECT id, nome, email, ativo FROM usuario "
                + "WHERE LOWER(email) = LOWER(?) AND senha = ? AND ativo = TRUE";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            ps.setString(2, SenhaUtil.hash(senha));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(new Usuario(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("email"),
                        rs.getBoolean("ativo")));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao autenticar usuário.", e);
        }
    }
}
