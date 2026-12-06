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
import model.Secretaria;
import model.Usuario;
import persistencia.ConexaoBD;

/**
 *
 * @author luc4s
 */
public class UsuarioDAO {

    /**
     * Valida login e senha no banco e já retorna a instância específica
     * (Professor ou Secretaria) para a SessaoUsuario.
     */
    public Usuario autenticar(String login, String senha) throws Exception {
        String sql = "SELECT u.idUsuario, u.nomeUsuario, u.loginInstitucional, u.senhaHash, "
                   + "p.nomeProfessor, s.idSecretaria "
                   + "FROM usuario u "
                   + "LEFT JOIN professor p ON p.idUsuario = u.idUsuario "
                   + "LEFT JOIN secretaria s ON s.idUsuario = u.idUsuario "
                   + "WHERE u.loginInstitucional = ? AND u.senhaHash = ?";

        Connection conn = ConexaoBD.getConexao();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, login.trim());
            stmt.setString(2, senha);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String user = rs.getString("loginInstitucional");
                    String pass = rs.getString("senhaHash");
                    String nomeProf = rs.getString("nomeProfessor");

                    if (nomeProf != null) {
                        return new Professor(user, pass, nomeProf);
                    }
                    if (rs.getObject("idSecretaria") != null) {
                        return new Secretaria(user, pass);
                    }
                    return new Usuario(user, pass);
                }
            }
        }
        return null;
    }

    public List<Usuario> listar() throws Exception {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT loginInstitucional, senhaHash FROM usuario ORDER BY loginInstitucional";

        Connection conn = ConexaoBD.getConexao();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(new Usuario(
                    rs.getString("loginInstitucional"),
                    rs.getString("senhaHash")
                ));
            }
        }
        return lista;
    }
}