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
import persistencia.DAO.AlunoDAO;
import persistencia.Feedback;
import persistencia.Listener.NavegacaoTurmaListener;
import persistencia.PersistenciaException;
import persistencia.SessaoUsuario;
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
        this.persistencia = new AlunoDAO();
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
        if (SessaoUsuario.bloquearSeProfessor(view, "cadastrar alunos")) {
            return;
        }

        if (turmaAtual == null) {
            Feedback.erro(view, "Nenhuma turma selecionada para cadastrar o aluno.");
            return;
        }

        String nome = view.getjNome().getText().trim();
        String matricula = view.getjMatricula().getText().trim();
        String telefone = view.getjTelefone().getText().trim();
        String mediaStr = view.getjMediaBimestral().getText().trim().replace(",", ".");
        String freqStr = view.getjFrequencia().getText().trim();

        if (nome.isEmpty() || matricula.isEmpty() || telefone.isEmpty()) {
            Feedback.erro(view, "Preencha nome, matrícula e telefone do aluno.");
            return;
        }

        if (!matricula.matches("[A-Za-z0-9]{1,15}")) {
            Feedback.erro(view, "A matrícula deve ser alfanumérica (letras e/ou números) com até 15 caracteres.");
            return;
        }

        try {
            double media = mediaStr.isEmpty() ? 0.0 : Double.parseDouble(mediaStr);
            int frequencia = freqStr.isEmpty() ? 0 : Integer.parseInt(freqStr);

            if (media < 0 || media > 10) {
                Feedback.erro(view, "A média deve estar entre 0 e 10.");
                return;
            }
            if (frequencia < 0) {
                Feedback.erro(view, "A frequência não pode ser negativa.");
                return;
            }
            int totalAulas = turmaAtual.getQuantidadesAulasBimestral();
            if (totalAulas > 0 && frequencia > totalAulas) {
                Feedback.erro(view, "A frequência não pode ultrapassar o total de aulas da turma (" + totalAulas + ").");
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
                telefone,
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
        view.getjTelefone().setText("");
        view.getjMediaBimestral().setText("");
        view.getjFrequencia().setText("");
    }
}