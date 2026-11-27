package controller;

import java.util.List;
import model.Professor;
import model.Secretaria;
import persistencia.DadosDeExemplo;
import view.Login;

public class ValidacaoLogin {
    private Login login;

    public static class LoginInvalidoException extends Exception {
        public LoginInvalidoException(String mensagem) {
            super(mensagem);
        }
    }

    public ValidacaoLogin(Login login) {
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
                    return true;
                }
            }
        } else if (perfil.equals("Secretaria")) {
            List<Secretaria> secretarias = DadosDeExemplo.secretarias();
            for (Secretaria s : secretarias) {
                if (s.getUser().equals(user) && s.getPassword().equals(senha)) {
                    return true;
                }
            }
        }

        throw erro("Usuário ou senha inválidos.");
    }
}