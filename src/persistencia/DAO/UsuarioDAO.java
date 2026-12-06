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
import persistencia.PersistenciaException;
import persistencia.SenhaUtil;

/**
 *
 * @author luc4s
 */
public class UsuarioDAO {

    public Usuario autenticar(String login, String senha) throws PersistenciaException {
        String sql = "SELECT u.idUsuario, u.nomeUsuario, u.loginInstitucional, u.senhaHash, "
                   + "p.nomeProfessor, s.idSecretaria "
                   + "FROM usuario u "
                   + "LEFT JOIN professor p ON p.idUsuario = u.idUsuario "
                   + "LEFT JOIN secretaria s ON s.idUsuario = u.idUsuario "
                   + "WHERE u.loginInstitucional = ?";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, login.trim());

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String hashSalvo = rs.getString("senhaHash");
                        if (!SenhaUtil.verificarSenha(senha, hashSalvo)) {
                            return null;
                        }

                        int idUsuario = rs.getInt("idUsuario");
                        String user = rs.getString("loginInstitucional");
                        String nomeProf = rs.getString("nomeProfessor");

                        if (nomeProf != null) {
                            Professor prof = new Professor(user, hashSalvo, nomeProf);
                            prof.setId(idUsuario);
                            return prof;
                        }
                        if (rs.getObject("idSecretaria") != null) {
                            Secretaria sec = new Secretaria(user, hashSalvo);
                            sec.setId(idUsuario);
                            return sec;
                        }
                        return new Usuario(idUsuario, user, hashSalvo);
                    }
                }
            }
            return null;
        } catch (PersistenciaException e) {
            throw e;
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao autenticar usuário: " + e.getMessage());
        }
    }

    public List<Usuario> listar() throws PersistenciaException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT idUsuario, loginInstitucional, senhaHash FROM usuario ORDER BY loginInstitucional";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    lista.add(new Usuario(
                        rs.getInt("idUsuario"),
                        rs.getString("loginInstitucional"),
                        rs.getString("senhaHash")
                    ));
                }
            }
            return lista;
        } catch (PersistenciaException e) {
            throw e;
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao listar usuários: " + e.getMessage());
        }
    }
}