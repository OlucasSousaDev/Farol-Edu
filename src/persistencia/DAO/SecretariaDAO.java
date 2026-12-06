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
import model.Secretaria;
import persistencia.ConexaoBD;

/**
 *
 * @author luc4s
 */
public class SecretariaDAO {

    public void inserir(Secretaria secretaria) throws Exception {
        String sqlNextUsuario = "SELECT COALESCE(MAX(idUsuario), 0) + 1 FROM usuario";
        String sqlNextSec     = "SELECT COALESCE(MAX(idSecretaria), 0) + 1 FROM secretaria";
        String sqlUsuario     = "INSERT INTO usuario (idUsuario, nomeUsuario, loginInstitucional, senhaHash) VALUES (?, ?, ?, ?)";
        String sqlSecretaria  = "INSERT INTO secretaria (idSecretaria, idUsuario) VALUES (?, ?)";

        Connection conn = ConexaoBD.getConexao();
        boolean autoCommitOriginal = conn.getAutoCommit();
        conn.setAutoCommit(false);

        try {
            int novoIdUsuario = 1;
            try (PreparedStatement st = conn.prepareStatement(sqlNextUsuario);
                 ResultSet rs = st.executeQuery()) {
                if (rs.next()) novoIdUsuario = rs.getInt(1);
            }

            int novoIdSecretaria = 1;
            try (PreparedStatement st = conn.prepareStatement(sqlNextSec);
                 ResultSet rs = st.executeQuery()) {
                if (rs.next()) novoIdSecretaria = rs.getInt(1);
            }

            try (PreparedStatement stmtUser = conn.prepareStatement(sqlUsuario)) {
                stmtUser.setInt(1, novoIdUsuario);
                stmtUser.setString(2, secretaria.getUser());
                stmtUser.setString(3, secretaria.getUser());
                stmtUser.setString(4, secretaria.getPassword());
                stmtUser.executeUpdate();
            }

            try (PreparedStatement stmtSec = conn.prepareStatement(sqlSecretaria)) {
                stmtSec.setInt(1, novoIdSecretaria);
                stmtSec.setInt(2, novoIdUsuario);
                stmtSec.executeUpdate();
            }

            conn.commit();
        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(autoCommitOriginal);
        }
    }

    public void alterar(Secretaria secretaria) throws Exception {
        String sql = "UPDATE usuario SET senhaHash = ? WHERE loginInstitucional = ?";

        Connection conn = ConexaoBD.getConexao();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, secretaria.getPassword());
            stmt.setString(2, secretaria.getUser());
            stmt.executeUpdate();
        }
    }

    public void excluir(String loginInstitucional) throws Exception {
        String sqlSecretaria = "DELETE FROM secretaria WHERE idUsuario = (SELECT idUsuario FROM usuario WHERE loginInstitucional = ?)";
        String sqlUsuario    = "DELETE FROM usuario WHERE loginInstitucional = ?";

        Connection conn = ConexaoBD.getConexao();
        boolean autoCommitOriginal = conn.getAutoCommit();
        conn.setAutoCommit(false);

        try {
            try (PreparedStatement stmtSec = conn.prepareStatement(sqlSecretaria)) {
                stmtSec.setString(1, loginInstitucional);
                stmtSec.executeUpdate();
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

    public List<Secretaria> listar() throws Exception {
        List<Secretaria> lista = new ArrayList<>();
        String sql = "SELECT u.loginInstitucional, u.senhaHash "
                   + "FROM secretaria s "
                   + "INNER JOIN usuario u ON s.idUsuario = u.idUsuario "
                   + "ORDER BY u.loginInstitucional";

        Connection conn = ConexaoBD.getConexao();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Secretaria s = new Secretaria(
                    rs.getString("loginInstitucional"),
                    rs.getString("senhaHash")
                );
                lista.add(s);
            }
        }
        return lista;
    }
}