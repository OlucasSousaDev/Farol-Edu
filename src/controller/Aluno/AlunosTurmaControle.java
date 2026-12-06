/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller.Aluno;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Aluno;
import model.Classificacao;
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

    private static final Locale LOCALE_BR = Locale.forLanguageTag("pt-BR");

    private final alunosTurma view;
    private final AlunoDAO persistencia;
    private Turma turmaAtual;
    private List<Aluno> alunosCarregados;
    private NavegacaoAlunoListener listener;

    public AlunosTurmaControle(alunosTurma view) {
        this.view = view;
        this.persistencia = new AlunoDAO();
        this.alunosCarregados = new ArrayList<>();
        configurarRendererFarol();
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

    private void configurarRendererFarol() {
        JTable tabela = view.getTableAlunos();
        if (tabela.getColumnModel().getColumnCount() > 4) {
            tabela.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                        boolean isSelected, boolean hasFocus, int row, int column) {
                    JLabel cell = (JLabel) super.getTableCellRendererComponent(
                            table, value, isSelected, hasFocus, row, column);
                    cell.setFont(cell.getFont().deriveFont(Font.BOLD));

                    if (!isSelected && value != null) {
                        String texto = value.toString();
                        if (Classificacao.NORMAL.getDescricao().equalsIgnoreCase(texto)) {
                            cell.setForeground(new Color(0, 128, 0));
                        } else if (Classificacao.ALERTA.getDescricao().equalsIgnoreCase(texto)) {
                            cell.setForeground(new Color(204, 153, 0));
                        } else if (Classificacao.CRITICO.getDescricao().equalsIgnoreCase(texto)) {
                            cell.setForeground(new Color(200, 0, 0));
                        } else {
                            cell.setForeground(table.getForeground());
                        }
                    }
                    return cell;
                }
            });
        }
    }

    public void recarregarTabela() {
        if (turmaAtual == null) {
            return;
        }

        DefaultTableModel modelo = (DefaultTableModel) view.getTableAlunos().getModel();
        modelo.setRowCount(0);

        Object selecionado = view.getBimestreCombobox().getSelectedItem();
        String bimestreSelecionado = (selecionado != null) ? selecionado.toString() : "1º bimestre";
        String bimestreAnterior = obterBimestreAnterior(bimestreSelecionado);

        try {
            alunosCarregados = persistencia.listagemPorTurmaEBimestre(turmaAtual.getId(), bimestreSelecionado);

            Map<String, Double> mediasAnteriores = new HashMap<>();
            if (bimestreAnterior != null) {
                for (Aluno ant : persistencia.listagemPorTurmaEBimestre(turmaAtual.getId(), bimestreAnterior)) {
                    mediasAnteriores.put(ant.getMatricula(), ant.getMediaBimestral());
                }
            }

            for (Aluno a : alunosCarregados) {
                Double mediaAnterior = mediasAnteriores.get(a.getMatricula());
                ClassificacaoService service = new ClassificacaoService(a, turmaAtual, mediaAnterior);
                Classificacao statusFarol = service.classificar();
                double freqPercentual = service.calcularPercentualFrequencia();

                modelo.addRow(new Object[]{
                    a.getNomeCompleto(),
                    String.format(LOCALE_BR, "%.1f", a.getMediaBimestral()),
                    String.format(LOCALE_BR, "%.0f%%", freqPercentual),
                    a.getOcorrencias(),
                    statusFarol.getDescricao()
                });
            }
        } catch (PersistenciaException ex) {
            Feedback.erro(view, ex.getMessage());
        }
    }

    private String obterBimestreAnterior(String bimestreAtual) {
        String digitos = bimestreAtual.replaceAll("\\D+", "");
        if (digitos.isEmpty()) {
            return null;
        }
        int num = Integer.parseInt(digitos);
        if (num <= 1 || num > 4) {
            return null;
        }
        return (num - 1) + "º bimestre";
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