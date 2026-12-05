/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller.Aluno;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import model.Aluno;
import model.Turma;
import persistencia.Aluno.AlunoCRUD;
import persistencia.Aluno.AlunoTXT;
import persistencia.Feedback;
import persistencia.Listener.NavegacaoTurmaListener;
import persistencia.PersistenciaException;
import view.Aluno.panelCadastroAluno;

/**
 *
 * @author Eryck
 */
public class CadastroAlunoControle {

    private final panelCadastroAluno view;
    private final AlunoCRUD persistencia;
    private Turma turmaAtual;
    private NavegacaoTurmaListener listener;

    public CadastroAlunoControle(panelCadastroAluno view) {
        this.view = view;
        this.persistencia = new AlunoTXT();
        configurarEventos();
    }

    public void setListener(NavegacaoTurmaListener listener) {
        this.listener = listener;
    }

    public void carregarTurma(Turma turma) {
        this.turmaAtual = turma;
        limparCampos();
    }

    private void configurarEventos() {
        view.getBtSalvar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                salvar();
            }
        });

        view.getBrVoltar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (listener != null) {
                    listener.aoVoltarParaTurmas();
                }
            }
        });
    }

    private void salvar() {
        if (turmaAtual == null) {
            Feedback.erro(view, "Nenhuma turma selecionada para cadastrar o aluno.");
            return;
        }

        String nome = view.getjNome().getText().trim();
        String matricula = view.getjMatricula().getText().trim();
        String mediaStr = view.getjMediaBimestral().getText().trim().replace(",", ".");
        String freqStr = view.getjFrequencia().getText().trim();

        if (nome.isEmpty() || matricula.isEmpty() || mediaStr.isEmpty() || freqStr.isEmpty()) {
            Feedback.erro(view, "Preencha todos os campos do aluno.");
            return;
        }

        try {
            double media = Double.parseDouble(mediaStr);
            int frequencia = Integer.parseInt(freqStr);

            if (media < 0 || media > 10) {
                Feedback.erro(view, "A média deve estar entre 0 e 10.");
                return;
            }
            if (frequencia < 0) {
                Feedback.erro(view, "A frequência não pode ser negativa.");
                return;
            }

            Aluno novoAluno = new Aluno(
                matricula,
                nome,
                turmaAtual.getNivelEscolar(),
                turmaAtual.getTurno(),
                "",
                "",
                0,
                frequencia,
                media,
                "",
                turmaAtual.getId()
            );

            persistencia.incluir(novoAluno);
            Feedback.sucesso(view, "Aluno cadastrado com sucesso na turma " + turmaAtual.getNome() + "!");
            limparCampos();

        } catch (NumberFormatException ex) {
            Feedback.erro(view, "Média bimestral deve ser número decimal e frequência deve ser número inteiro.");
        } catch (PersistenciaException ex) {
            Feedback.erro(view, ex.getMessage());
        }
    }

    private void limparCampos() {
        view.getjNome().setText("");
        view.getjMatricula().setText("");
        view.getjMediaBimestral().setText("");
        view.getjFrequencia().setText("");
    }
}