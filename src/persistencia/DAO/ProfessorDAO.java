/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.Professor;
import persistencia.ConexaoBD;

/**
 *
 * @author luc4s
 */
public class ProfessorDAO {

    public void inserir(Professor professor) throws Exception {
        String sqlNextUsuario = "SELECT COALESCE(MAX(idUsuario), 0) + 1 FROM usuario";
        String sqlNextProf    = "SELECT COALESCE(MAX(idProfessor), 0) + 1 FROM professor";
        String sqlUsuario     = "INSERT INTO usuario (idUsuario, nomeUsuario, loginInstitucional, senhaHash) VALUES (?, ?, ?, ?)";
        String sqlProfessor   = "INSERT INTO professor (idProfessor, nomeProfessor, idUsuario) VALUES (?, ?, ?)";

        Connection conn = ConexaoBD.getConexao();
        boolean autoCommitOriginal = conn.getAutoCommit();
        conn.setAutoCommit(false);

        try {
            int novoIdUsuario = 1;
            try (PreparedStatement st = conn.prepareStatement(sqlNextUsuario);
                 ResultSet rs = st.executeQuery()) {
                if (rs.next()) novoIdUsuario = rs.getInt(1);
            }

            int novoIdProfessor = 1;
            try (PreparedStatement st = conn.prepareStatement(sqlNextProf);
                 ResultSet rs = st.executeQuery()) {
                if (rs.next()) novoIdProfessor = rs.getInt(1);
            }

            try (PreparedStatement stmtUser = conn.prepareStatement(sqlUsuario)) {
                stmtUser.setInt(1, novoIdUsuario);
                stmtUser.setString(2, professor.getNome());
                stmtUser.setString(3, professor.getUser());
                stmtUser.setString(4, professor.getPassword());
                stmtUser.executeUpdate();
            }

            try (PreparedStatement stmtProf = conn.prepareStatement(sqlProfessor)) {
                stmtProf.setInt(1, novoIdProfessor);
                stmtProf.setString(2, professor.getNome());
                stmtProf.setInt(3, novoIdUsuario);
                stmtProf.executeUpdate();
            }

            conn.commit();
        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(autoCommitOriginal);
        }
    }

    public void alterar(Professor professor) throws Exception {
        String sqlUsuario   = "UPDATE usuario SET nomeUsuario = ?, senhaHash = ? WHERE loginInstitucional = ?";
        String sqlProfessor = "UPDATE professor SET nomeProfessor = ? "
                            + "WHERE idUsuario = (SELECT idUsuario FROM usuario WHERE loginInstitucional = ?)";

        Connection conn = ConexaoBD.getConexao();
        boolean autoCommitOriginal = conn.getAutoCommit();
        conn.setAutoCommit(false);

        try {
            try (PreparedStatement stmtUser = conn.prepareStatement(sqlUsuario)) {
                stmtUser.setString(1, professor.getNome());
                stmtUser.setString(2, professor.getPassword());
                stmtUser.setString(3, professor.getUser());
                stmtUser.executeUpdate();
            }

            try (PreparedStatement stmtProf = conn.prepareStatement(sqlProfessor)) {
                stmtProf.setString(1, professor.getNome());
                stmtProf.setString(2, professor.getUser());
                stmtProf.executeUpdate();
            }

            conn.commit();
        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(autoCommitOriginal);
        }
    }

    public void excluir(String loginInstitucional) throws Exception {
        String sqlProfessor = "DELETE FROM professor WHERE idUsuario = (SELECT idUsuario FROM usuario WHERE loginInstitucional = ?)";
        String sqlUsuario   = "DELETE FROM usuario WHERE loginInstitucional = ?";

        Connection conn = ConexaoBD.getConexao();
        boolean autoCommitOriginal = conn.getAutoCommit();
        conn.setAutoCommit(false);

        try {
            try (PreparedStatement stmtProf = conn.prepareStatement(sqlProfessor)) {
                stmtProf.setString(1, loginInstitucional);
                stmtProf.executeUpdate();
            }

            try (PreparedStatement stmtUser = conn.prepareStatement(sqlUsuario)) {
                stmtUser.setString(1, loginInstitucional);
                stmtUser.executeUpdate();
            }

            conn.commit();
        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(autoCommitOriginal);
        }
    }

    public List<Professor> listar() throws Exception {
        List<Professor> lista = new ArrayList<>();
        String sql = "SELECT u.loginInstitucional, u.senhaHash, p.nomeProfessor "
                   + "FROM professor p "
                   + "INNER JOIN usuario u ON p.idUsuario = u.idUsuario "
                   + "ORDER BY p.nomeProfessor";

        Connection conn = ConexaoBD.getConexao();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Professor p = new Professor(
                    rs.getString("loginInstitucional"),
                    rs.getString("senhaHash"),
                    rs.getString("nomeProfessor")
                );
                lista.add(p);
            }
        }
        return lista;
    }
}