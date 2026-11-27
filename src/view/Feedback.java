package view;

import javax.swing.JOptionPane;
import java.awt.Component;

public class Feedback {

    public static void sucesso(Component tela, String mensagem) {
        JOptionPane.showMessageDialog(tela, mensagem, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void erro(Component tela, String mensagem) {
        JOptionPane.showMessageDialog(tela, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public static void aviso(Component tela, String mensagem) {
        JOptionPane.showMessageDialog(tela, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirmar(Component tela, String pergunta) {
        int resp = JOptionPane.showConfirmDialog(tela, pergunta, "Confirmar", JOptionPane.YES_NO_OPTION);
        return resp == JOptionPane.YES_OPTION;
    }
}