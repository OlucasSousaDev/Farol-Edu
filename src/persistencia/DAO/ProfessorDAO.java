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
import model.Professor;
import persistencia.ConexaoBD;
import persistencia.PersistenciaException;
import persistencia.SenhaUtil;

/**
 *
 * @author luc4s
 */
public class ProfessorDAO {

    public void inserir(Professor professor) throws PersistenciaException {
        String sqlNextUsuario = "SELECT COALESCE(MAX(idUsuario), 0) + 1 FROM usuario";
        String sqlNextProf    = "SELECT COALESCE(MAX(idProfessor), 0) + 1 FROM professor";
        String sqlUsuario     = "INSERT INTO usuario (idUsuario, nomeUsuario, loginInstitucional, senhaHash) VALUES (?, ?, ?, ?)";
        String sqlProfessor   = "INSERT INTO professor (idProfessor, nomeProfessor, idUsuario) VALUES (?, ?, ?)";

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

            int novoIdProfessor = 1;
            try (PreparedStatement st = conn.prepareStatement(sqlNextProf);
                 ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    novoIdProfessor = rs.getInt(1);
                }
            }

            try (PreparedStatement stmtUser = conn.prepareStatement(sqlUsuario)) {
                stmtUser.setInt(1, novoIdUsuario);
                stmtUser.setString(2, professor.getNome().trim());
                stmtUser.setString(3, professor.getUser().trim());
                stmtUser.setString(4, SenhaUtil.gerarHash(professor.getPassword()));
                stmtUser.executeUpdate();
            }

            try (PreparedStatement stmtProf = conn.prepareStatement(sqlProfessor)) {
                stmtProf.setInt(1, novoIdProfessor);
                stmtProf.setString(2, professor.getNome().trim());
                stmtProf.setInt(3, novoIdUsuario);
                stmtProf.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            rollbackSilencioso(conn);
            if ("23505".equals(e.getSQLState())) {
                throw new PersistenciaException("Já existe um usuário com este nome ou login institucional.");
            }
            throw new PersistenciaException("Erro ao cadastrar professor: " + e.getMessage());
        } catch (Exception e) {
            rollbackSilencioso(conn);
            throw new PersistenciaException("Erro ao cadastrar professor: " + e.getMessage());
        } finally {
            restaurarAutoCommit(conn, autoCommitOriginal);
        }
    }

    public void alterar(Professor professor) throws PersistenciaException {
        String sqlUsuario   = "UPDATE usuario SET nomeUsuario = ?, senhaHash = ? WHERE loginInstitucional = ?";
        String sqlProfessor = "UPDATE professor SET nomeProfessor = ? "
                            + "WHERE idUsuario = (SELECT idUsuario FROM usuario WHERE loginInstitucional = ?)";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = ConexaoBD.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            String senhaParaGravar = professor.getPassword().contains(":")
                    ? professor.getPassword()
                    : SenhaUtil.gerarHash(professor.getPassword());

            try (PreparedStatement stmtUser = conn.prepareStatement(sqlUsuario)) {
                stmtUser.setString(1, professor.getNome().trim());
                stmtUser.setString(2, senhaParaGravar);
                stmtUser.setString(3, professor.getUser().trim());
                int linhas = stmtUser.executeUpdate();
                if (linhas == 0) {
                    throw new PersistenciaException("Professor não encontrado para atualização.");
                }
            }

            try (PreparedStatement stmtProf = conn.prepareStatement(sqlProfessor)) {
                stmtProf.setString(1, professor.getNome().trim());
                stmtProf.setString(2, professor.getUser().trim());
                stmtProf.executeUpdate();
            }

            conn.commit();
        } catch (PersistenciaException e) {
            rollbackSilencioso(conn);
            throw e;
        } catch (Exception e) {
            rollbackSilencioso(conn);
            throw new PersistenciaException("Erro ao alterar professor: " + e.getMessage());
        } finally {
            restaurarAutoCommit(conn, autoCommitOriginal);
        }
    }

    public void excluir(String loginInstitucional) throws PersistenciaException {
        String sqlProfessor = "DELETE FROM professor WHERE idUsuario = (SELECT idUsuario FROM usuario WHERE loginInstitucional = ?)";
        String sqlUsuario   = "DELETE FROM usuario WHERE loginInstitucional = ?";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = ConexaoBD.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement stmtProf = conn.prepareStatement(sqlProfessor)) {
                stmtProf.setString(1, loginInstitucional.trim());
                stmtProf.executeUpdate();
            }

            try (PreparedStatement stmtUser = conn.prepareStatement(sqlUsuario)) {
                stmtUser.setString(1, loginInstitucional.trim());
                int linhas = stmtUser.executeUpdate();
                if (linhas == 0) {
                    throw new PersistenciaException("Professor não encontrado para exclusão.");
                }
            }

            conn.commit();
        } catch (SQLException e) {
            rollbackSilencioso(conn);
            if ("23503".equals(e.getSQLState())) {
                throw new PersistenciaException("Não é possível excluir o professor pois ele está vinculado a uma ou mais turmas.");
            }
            throw new PersistenciaException("Erro ao excluir professor: " + e.getMessage());
        } catch (PersistenciaException e) {
            rollbackSilencioso(conn);
            throw e;
        } catch (Exception e) {
            rollbackSilencioso(conn);
            throw new PersistenciaException("Erro ao excluir professor: " + e.getMessage());
        } finally {
            restaurarAutoCommit(conn, autoCommitOriginal);
        }
    }

    public List<Professor> listar() throws PersistenciaException {
        List<Professor> lista = new ArrayList<>();
        String sql = "SELECT u.idUsuario, u.loginInstitucional, u.senhaHash, p.nomeProfessor "
                   + "FROM professor p "
                   + "INNER JOIN usuario u ON p.idUsuario = u.idUsuario "
                   + "ORDER BY p.nomeProfessor";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    Professor p = new Professor(
                        rs.getString("loginInstitucional"),
                        rs.getString("senhaHash"),
                        rs.getString("nomeProfessor")
                    );
                    p.setId(rs.getInt("idUsuario"));
                    lista.add(p);
                }
            }
            return lista;
        } catch (PersistenciaException e) {
            throw e;
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao listar professores: " + e.getMessage());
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