/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import java.util.List;
import model.Professor;
import model.Secretaria;
import persistencia.SessaoUsuario;
import persistencia.DadosDeExemplo;
import view.Principal.Login;

public class ControleLogin {
    private Login login;

    public static class LoginInvalidoException extends Exception {
        public LoginInvalidoException(String mensagem) {
            super(mensagem);
        }
    }

    public ControleLogin(Login login) {
        this.login = login;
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

        if (perfil.equals("Professor")) {
            List<Professor> professores = DadosDeExemplo.professores();
            for (Professor p : professores) {
                if (p.getUser().equals(user) && p.getPassword().equals(senha)) {
                    SessaoUsuario.setPerfilLogado("Professor");
                    return true;
                }
            }
        } else if (perfil.equals("Secretaria")) {
            List<Secretaria> secretarias = DadosDeExemplo.secretarias();
            for (Secretaria s : secretarias) {
                if (s.getUser().equals(user) && s.getPassword().equals(senha)) {
                    SessaoUsuario.setPerfilLogado("Secretaria");
                    return true;
                }
            }
        }

        throw erro("Usuário ou senha inválidos.");
    }
}