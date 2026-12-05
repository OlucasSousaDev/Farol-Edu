/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller.Aluno;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import model.Aluno;
import persistencia.SessaoUsuario;
import model.Turma;
import persistencia.Aluno.AlunoCRUD;
import persistencia.Aluno.AlunoTXT;
import persistencia.Feedback;
import persistencia.Listener.NavegacaoAlunoListener;
import persistencia.PersistenciaException;
import view.Aluno.EditarAluno;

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
        view.getTfMediaEdit().setText(String.valueOf(aluno.getMediaBimestral()).replace(".", ","));
        view.getTfFrequenciaEdit().setText(String.valueOf(aluno.getFrquencia()));
        view.getTfOcorrenciaEdit1().setText(String.valueOf(aluno.getOcorrencias()));
    }

    private void configurarEventos() {
        view.getBtnSalvar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                salvarEdicao();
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

    private void salvarEdicao() {
        if (alunoAtual == null) {
            return;
        }

        try {
            String nome = view.getTfNomeEdit().getText().trim();
            if (nome.isEmpty()) {
                Feedback.erro(view, "O nome do aluno não pode ficar vazio.");
                return;
            }

            if (SessaoUsuario.isProfessor() && !nome.equals(alunoAtual.getNomeCompleto())) {
                Feedback.erro(view, "Acesso negado: perfil Professor não pode alterar o nome do aluno.");
                view.getTfNomeEdit().setText(alunoAtual.getNomeCompleto());
                return;
            }

            double media = Double.parseDouble(view.getTfMediaEdit().getText().trim().replace(",", "."));
            int frequencia = Integer.parseInt(view.getTfFrequenciaEdit().getText().trim());
            int ocorrencias = Integer.parseInt(view.getTfOcorrenciaEdit1().getText().trim());

            if (media < 0 || media > 10) {
                Feedback.erro(view, "A média deve estar entre 0 e 10.");
                return;
            }
            if (frequencia < 0) {
                Feedback.erro(view, "A frequência não pode ser negativa.");
                return;
            }
            if (ocorrencias < 0) {
                Feedback.erro(view, "O número de ocorrências não pode ser negativo.");
                return;
            }

            alunoAtual.setNomeCompleto(nome);
            alunoAtual.setMediaBimestral(media);
            alunoAtual.setFrquencia(frequencia);
            alunoAtual.setOcorrencias(ocorrencias);

            persistencia.alterar(alunoAtual);
            Feedback.sucesso(view, "Aluno atualizado com sucesso!");

            if (listener != null && turmaAtual != null) {
                listener.aoVoltarParaAlunosTurma(turmaAtual);
            }
        } catch (NumberFormatException ex) {
            Feedback.erro(view, "Informe valores numéricos válidos para média, frequência e ocorrências.");
        } catch (PersistenciaException ex) {
            Feedback.erro(view, ex.getMessage());
        }
    }
}