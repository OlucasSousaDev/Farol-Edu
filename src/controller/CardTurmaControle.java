/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

/**
 *
 * @author loren
 */
import java.awt.Dimension;
import java.util.List;
import javax.swing.JPanel;
import model.Turma;
import persistencia.DadosDeExemplo;
import view.CardTurma;
import view.TelaInicio;

public class CardTurmaControle {

    private final TelaInicio telaInicio;

    public CardTurmaControle(TelaInicio telaInicio) {
        this.telaInicio = telaInicio;
    }   

    public void carregarCards() {
        JPanel painel = telaInicio.getPainelCards();
        painel.removeAll();

        List<Turma> lista = DadosDeExemplo.turmas();
        for (Turma turma : lista) {
            painel.add(criarCard(turma));
        }

        painel.revalidate();
        painel.repaint();
    }

    private CardTurma criarCard(Turma turma) {
        CardTurma card = new CardTurma();
        card.setPreferredSize(new Dimension(210, 180));
        card.getLblNomeTurma().setText(turma.getNome());
        card.getLblAno().setText(turma.getAnoLetivo());

        card.getBtnEditar().addActionListener(e -> editarTurma(turma));
        card.getBtnAnalisar().addActionListener(e -> analisarTurma(turma));

        return card;
    }

    private void editarTurma(Turma turma) {
    }

    private void analisarTurma(Turma turma) {
    }
}

