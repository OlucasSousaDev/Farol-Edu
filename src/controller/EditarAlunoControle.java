/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import model.Aluno;
import model.Turma;
import persistencia.Aluno.AlunoCRUD;
import persistencia.Aluno.AlunoTXT;
import persistencia.Feedback;
import persistencia.Listener.NavegacaoAlunoListener;
import persistencia.PersistenciaException;
import view.EditarAluno;

/**
 *
 * @author Eryck
 */
public class EditarAlunoControle {

    private final EditarAluno view;
    private final AlunoCRUD persistencia;
    private Aluno alunoAtual;
    private Turma turmaAtual;
    private NavegacaoAlunoListener listener;

    public EditarAlunoControle(EditarAluno view) {
        this.view = view;
        this.persistencia = new AlunoTXT();
        configurarEventos();
    }

    public void setListener(NavegacaoAlunoListener listener) {
        this.listener = listener;
    }

    public void carregarAluno(Aluno aluno, Turma turma) {
        this.alunoAtual = aluno;
        this.turmaAtual = turma;
        view.getTfNomeEdit().setText(aluno.getNomeCompleto());
        view.getTfMediaEdit().setText(String.valueOf(aluno.getMediaBimestral()));
        view.getTfFrequenciaEdit().setText(String.valueOf(aluno.getFrquencia()));
    }

    private void configurarEventos() {
        view.getBtnSalvar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                salvarAlteracoes();
            }
        });

        view.getBtnVoltar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (listener != null && turmaAtual != null) {
                    listener.aoVoltarParaAlunosTurma(turmaAtual);
                }
            }
        });
    }

    private void salvarAlteracoes() {
        if (alunoAtual == null) {
            return;
        }

        String nome = view.getTfNomeEdit().getText().trim();
        String mediaStr = view.getTfMediaEdit().getText().trim().replace(",", ".");
        String freqStr = view.getTfFrequenciaEdit().getText().trim();

        if (nome.isEmpty() || mediaStr.isEmpty() || freqStr.isEmpty()) {
            Feedback.erro(view, "Preencha todos os campos.");
            return;
        }

        try {
            double media = Double.parseDouble(mediaStr);
            int frequencia = Integer.parseInt(freqStr);

            alunoAtual.setNomeCompleto(nome);
            alunoAtual.setMediaBimestral(media);
            alunoAtual.setFrquencia(frequencia);

            persistencia.alterar(alunoAtual);
            Feedback.sucesso(view, "Dados do aluno atualizados com sucesso!");

            if (listener != null && turmaAtual != null) {
                listener.aoVoltarParaAlunosTurma(turmaAtual);
            }

        } catch (NumberFormatException ex) {
            Feedback.erro(view, "Média bimestral deve ser número decimal e frequência deve ser número inteiro.");
        } catch (PersistenciaException ex) {
            Feedback.erro(view, ex.getMessage());
        }
    }
}