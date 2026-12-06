/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller.Turma;

import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JPanel;
import model.Turma;
import persistencia.DAO.TurmaDAO;
import persistencia.Feedback;
import persistencia.Listener.NavegacaoTurmaListener;
import persistencia.PersistenciaException;
import persistencia.Turma.TurmaCRUD;
import view.Turma.CardTurma;

/**
 *
 * @author loren
 */
public class CardTurmaControle {

    private final JPanel painelDestino;
    private final TurmaCRUD persistencia;
    private NavegacaoTurmaListener listener;

    public CardTurmaControle(JPanel painelDestino) {
        this.painelDestino = painelDestino;
        this.persistencia = new TurmaDAO();
    }

    public void setListener(NavegacaoTurmaListener listener) {
        this.listener = listener;
    }

    public void carregarCards() {
        painelDestino.removeAll();

        try {
            for (Turma turma : persistencia.listagem()) {
                painelDestino.add(criarCard(turma));
            }
        } catch (PersistenciaException ex) {
            Feedback.erro(painelDestino, ex.getMessage());
        }

        painelDestino.revalidate();
        painelDestino.repaint();
    }

    private CardTurma criarCard(final Turma turma) {
        CardTurma card = new CardTurma();
        card.setPreferredSize(new Dimension(210, 180));
        card.getLblNomeTurma().setText(turma.getNome());
        card.getLblAno().setText(turma.getAnoLetivo());

        card.getBtnEditar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (listener != null) {
                    listener.aoEditar(turma);
                }
            }
        });

        card.getBtnAnalisar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (listener != null) {
                    listener.aoAnalisar(turma);
                }
            }
        });

        return card;
    }
}