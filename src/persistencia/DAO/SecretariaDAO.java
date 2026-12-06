/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Secretaria;
import persistencia.ConexaoBD;
import persistencia.PersistenciaException;
import persistencia.SenhaUtil;

/**
 *
 * @author luc4s
 */
public class SecretariaDAO {

    public void inserir(Secretaria secretaria) throws PersistenciaException {
        String sqlNextUsuario = "SELECT COALESCE(MAX(idUsuario), 0) + 1 FROM usuario";
        String sqlNextSec     = "SELECT COALESCE(MAX(idSecretaria), 0) + 1 FROM secretaria";
        String sqlUsuario     = "INSERT INTO usuario (idUsuario, nomeUsuario, loginInstitucional, senhaHash) VALUES (?, ?, ?, ?)";
        String sqlSecretaria  = "INSERT INTO secretaria (idSecretaria, idUsuario) VALUES (?, ?)";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = ConexaoBD.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            int novoIdUsuario = 1;
            try (PreparedStatement st = conn.prepareStatement(sqlNextUsuario);
                 ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    novoIdUsuario = rs.getInt(1);
                }
            }

            int novoIdSecretaria = 1;
            try (PreparedStatement st = conn.prepareStatement(sqlNextSec);
                 ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    novoIdSecretaria = rs.getInt(1);
                }
            }

            try (PreparedStatement stmtUser = conn.prepareStatement(sqlUsuario)) {
                stmtUser.setInt(1, novoIdUsuario);
                stmtUser.setString(2, secretaria.getUser().trim());
                stmtUser.setString(3, secretaria.getUser().trim());
                stmtUser.setString(4, SenhaUtil.gerarHash(secretaria.getPassword()));
                stmtUser.executeUpdate();
            }

            try (PreparedStatement stmtSec = conn.prepareStatement(sqlSecretaria)) {
                stmtSec.setInt(1, novoIdSecretaria);
                stmtSec.setInt(2, novoIdUsuario);
                stmtSec.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            rollbackSilencioso(conn);
            if ("23505".equals(e.getSQLState())) {
                throw new PersistenciaException("Já existe um usuário com este login institucional.");
            }
            throw new PersistenciaException("Erro ao cadastrar secretaria: " + e.getMessage());
        } catch (Exception e) {
            rollbackSilencioso(conn);
            throw new PersistenciaException("Erro ao cadastrar secretaria: " + e.getMessage());
        } finally {
            restaurarAutoCommit(conn, autoCommitOriginal);
        }
    }

    public void alterar(Secretaria secretaria) throws PersistenciaException {
        String sql = "UPDATE usuario SET senhaHash = ? WHERE loginInstitucional = ?";

        try {
            Connection conn = ConexaoBD.getConexao();
            String senhaParaGravar = secretaria.getPassword().contains(":")
                    ? secretaria.getPassword()
                    : SenhaUtil.gerarHash(secretaria.getPassword());

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, senhaParaGravar);
                stmt.setString(2, secretaria.getUser().trim());
                int linhas = stmt.executeUpdate();
                if (linhas == 0) {
                    throw new PersistenciaException("Usuário da secretaria não encontrado.");
                }
            }
        } catch (PersistenciaException e) {
            throw e;
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao alterar secretaria: " + e.getMessage());
        }
    }

    public void excluir(String loginInstitucional) throws PersistenciaException {
        String sqlSecretaria = "DELETE FROM secretaria WHERE idUsuario = (SELECT idUsuario FROM usuario WHERE loginInstitucional = ?)";
        String sqlUsuario    = "DELETE FROM usuario WHERE loginInstitucional = ?";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = ConexaoBD.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement stmtSec = conn.prepareStatement(sqlSecretaria)) {
                stmtSec.setString(1, loginInstitucional.trim());
                stmtSec.executeUpdate();
            }

            try (PreparedStatement stmtUser = conn.prepareStatement(sqlUsuario)) {
                stmtUser.setString(1, loginInstitucional.trim());
                int linhas = stmtUser.executeUpdate();
                if (linhas == 0) {
                    throw new PersistenciaException("Usuário da secretaria não encontrado.");
                }
            }

            conn.commit();
        } catch (Exception e) {
            rollbackSilencioso(conn);
            throw new PersistenciaException("Erro ao excluir secretaria: " + e.getMessage());
        } finally {
            restaurarAutoCommit(conn, autoCommitOriginal);
        }
    }

    public List<Secretaria> listar() throws PersistenciaException {
        List<Secretaria> lista = new ArrayList<>();
        String sql = "SELECT u.idUsuario, u.loginInstitucional, u.senhaHash "
                   + "FROM secretaria s "
                   + "INNER JOIN usuario u ON s.idUsuario = u.idUsuario "
                   + "ORDER BY u.loginInstitucional";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    Secretaria s = new Secretaria(
                        rs.getString("loginInstitucional"),
                        rs.getString("senhaHash")
                    );
                    s.setId(rs.getInt("idUsuario"));
                    lista.add(s);
                }
            }
            return lista;
        } catch (PersistenciaException e) {
            throw e;
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao listar secretaria: " + e.getMessage());
        }
    }

    private void rollbackSilencioso(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void restaurarAutoCommit(Connection conn, boolean autoCommitOriginal) {
        if (conn != null) {
            try {
                conn.setAutoCommit(autoCommitOriginal);
            } catch (SQLException ignored) {
            }
        }
    }
}