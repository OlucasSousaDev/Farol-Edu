/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;

import java.awt.Component;
import persistencia.Feedback;

/**
 *
 * @author Eryck
 */
public class SessaoUsuario {

    private static String perfilLogado = "";

    public static void setPerfilLogado(String perfil) {
        perfilLogado = perfil;
    }

    public static String getPerfilLogado() {
        return perfilLogado;
    }

    public static boolean isProfessor() {
        return "Professor".equalsIgnoreCase(perfilLogado);
    }

    public static boolean bloquearSeProfessor(Component tela, String acao) {
        if (isProfessor()) {
            Feedback.erro(tela, "Acesso negado: perfil Professor não tem permissão para " + acao + ".");
            return true;
        }
        return false;
    }
}