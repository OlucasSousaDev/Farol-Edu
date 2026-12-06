/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller.Aluno;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.Aluno;
import model.Turma;
import persistencia.DAO.AlunoDAO;
import persistencia.Feedback;
import persistencia.Listener.NavegacaoAlunoListener;
import persistencia.PersistenciaException;
import persistencia.SessaoUsuario;
import service.ClassificacaoService;
import view.Turma.alunosTurma;

/**
 *
 * @author luc4s
 */
public class AlunosTurmaControle {

    private final alunosTurma view;
    private final AlunoDAO persistencia;
    private Turma turmaAtual;
    private List<Aluno> alunosCarregados;
    private NavegacaoAlunoListener listener;

    public AlunosTurmaControle(alunosTurma view) {
        this.view = view;
        this.persistencia = new AlunoDAO();
        this.alunosCarregados = new ArrayList<>();
        configurarEventos();
    }

    public void setListener(NavegacaoAlunoListener listener) {
        this.listener = listener;
    }

    public void carregarTurma(Turma turma) {
        this.turmaAtual = turma;
        view.getTitleNomeTurma().setText(turma.getNome());
        view.getAnoTurma().setText(turma.getAnoLetivo());
        recarregarTabela();
    }

    public void recarregarTabela() {
        if (turmaAtual == null) {
            return;
        }

        DefaultTableModel modelo = (DefaultTableModel) view.getTableAlunos().getModel();
        modelo.setRowCount(0);

        String bimestreSelecionado = view.getBimestreCombobox().getSelectedItem().toString();

        try {
            alunosCarregados = persistencia.listagemPorTurmaEBimestre(turmaAtual.getId(), bimestreSelecionado);
            for (Aluno a : alunosCarregados) {
                ClassificacaoService service = new ClassificacaoService(a, turmaAtual);
                String statusFarol = service.classificacao();
                double freqPercentual = service.calcularPercentualFrequencia();

                modelo.addRow(new Object[]{
                    a.getNomeCompleto(),
                    String.format("%.1f", a.getMediaBimestral()),
                    String.format("%.0f%%", freqPercentual),
                    a.getOcorrencias(),
                    statusFarol
                });
            }
        } catch (PersistenciaException ex) {
            Feedback.erro(view, ex.getMessage());
        }
    }

    private void configurarEventos() {
        view.getBtnEditarAluno().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editarSelecionado();
            }
        });

        view.getBtnExcluir().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                excluirSelecionado();
            }
        });

        view.getBimestreCombobox().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                recarregarTabela();
            }
        });
    }

    private void editarSelecionado() {
        int linha = view.getTableAlunos().getSelectedRow();
        if (linha < 0 || linha >= alunosCarregados.size()) {
            Feedback.erro(view, "Selecione um aluno na tabela para editar.");
            return;
        }

        Aluno alunoSelecionado = alunosCarregados.get(linha);
        if (listener != null) {
            listener.aoEditarAluno(alunoSelecionado, turmaAtual);
        }
    }

    private void excluirSelecionado() {
        if (SessaoUsuario.bloquearSeProfessor(view, "excluir alunos")) {
            return;
        }

        int linha = view.getTableAlunos().getSelectedRow();
        if (linha < 0 || linha >= alunosCarregados.size()) {
            Feedback.erro(view, "Selecione um aluno na tabela para excluir.");
            return;
        }

        Aluno alunoSelecionado = alunosCarregados.get(linha);
        int opcao = JOptionPane.showConfirmDialog(
            view,
            "Deseja realmente excluir o aluno " + alunoSelecionado.getNomeCompleto() + "?",
            "Confirmar Exclusão",
            JOptionPane.YES_NO_OPTION
        );

        if (opcao == JOptionPane.YES_OPTION) {
            try {
                persistencia.excluir(alunoSelecionado.getMatricula());
                Feedback.sucesso(view, "Aluno excluído com sucesso!");
                recarregarTabela();
            } catch (PersistenciaException ex) {
                Feedback.erro(view, ex.getMessage());
            }
        }
    }
}