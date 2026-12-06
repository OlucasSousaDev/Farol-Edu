/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import model.Professor;
import model.Secretaria;
import model.Usuario;
import persistencia.DAO.UsuarioDAO;
import persistencia.SessaoUsuario;
import view.Principal.Login;

/**
 *
 * @author Eryck
 */
public class ControleLogin {

    private Login login;
    private final UsuarioDAO usuarioDAO;

    public static class LoginInvalidoException extends Exception {
        public LoginInvalidoException(String mensagem) {
            super(mensagem);
        }
    }

    public ControleLogin(Login login) {
        this.login = login;
        this.usuarioDAO = new UsuarioDAO();
    }

    private LoginInvalidoException erro(String mensagem) {
        return new LoginInvalidoException(mensagem);
    }

    public boolean validar(String user, String senha, String perfil) throws LoginInvalidoException {
        if (user.isBlank() || senha.isBlank()) {
            throw erro("Preencha usuário e senha.");
        }
        if (perfil == null || perfil.equals("Selecione")) {
            throw erro("Selecione o perfil.");
        }

        try {
            Usuario autenticado = usuarioDAO.autenticar(user, senha);

            if (autenticado == null) {
                throw erro("Usuário ou senha inválidos.");
            }

            if (perfil.equalsIgnoreCase("Professor") && autenticado instanceof Professor) {
                SessaoUsuario.iniciarSessao(autenticado, "Professor");
                return true;
            }

            if (perfil.equalsIgnoreCase("Secretaria") && autenticado instanceof Secretaria) {
                SessaoUsuario.iniciarSessao(autenticado, "Secretaria");
                return true;
            }

            throw erro("Perfil selecionado não corresponde ao usuário.");

        } catch (LoginInvalidoException e) {
            throw e;
        } catch (Exception e) {
            throw erro("Erro ao conectar com o banco de dados: " + e.getMessage());
        }
    }
}