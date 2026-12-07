/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller.Turma;

import javax.swing.DefaultComboBoxModel;
import model.Professor;
import model.Turma;
import persistencia.DAO.ProfessorDAO;
import persistencia.Feedback;
import persistencia.PersistenciaException;
import persistencia.SessaoUsuario;
import persistencia.Turma.TurmaCRUD;
import view.Turma.panelCadastroTurma;

/**
 *
 * @author loren
 */
public class CadastroTurmaControle {

    private final panelCadastroTurma view;
    private final TurmaCRUD persistencia;
    private final ProfessorDAO professorDAO;
    private Runnable aoSalvarCallback;

    public CadastroTurmaControle(panelCadastroTurma view, TurmaCRUD persistencia) {
        this.view = view;
        this.persistencia = persistencia;
        this.professorDAO = new ProfessorDAO();
        carregarProfessor();
        this.view.getBtnSalvar().addActionListener(e -> salvar());
    }

    public void setAoSalvarCallback(Runnable aoSalvarCallback) {
        this.aoSalvarCallback = aoSalvarCallback;
    }

    private void carregarProfessor() {
        DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>();
        modelo.addElement("Selecione");
        try {
            for (Professor p : professorDAO.listar()) {
                modelo.addElement(p.getNome());
            }
        } catch (Exception ex) {
            Feedback.erro(view, "Erro ao carregar professores: " + ex.getMessage());
        }
        view.getCbProfessor().setModel(modelo);
    }

    private void salvar() {
        if (SessaoUsuario.bloquearSeProfessor(view, "cadastrar turmas")) {
            return;
        }

        String nome = view.getTxtNome().getText().trim();
        String ano = view.getTxtAno().getText().trim();
        String dias = view.getTxtdias().getText().trim();
        String nivel = view.getCbNivelEscolar().getSelectedItem().toString().trim();
        String professor = view.getCbProfessor().getSelectedItem().toString().trim();

        if (nome.isBlank() || ano.isBlank() || dias.isBlank()
                || "Selecione".equals(nivel) || "Selecione".equals(professor)) {
            Feedback.aviso(view, "Preencha todos os campos.");
            return;
        }

        int aulas;
        try {
            aulas = Integer.parseInt(dias);
        } catch (NumberFormatException ex) {
            Feedback.erro(view, "Dias previstos deve ser um número.");
            return;
        }

        try {
            Turma turma = new Turma(nome, ano, "1º bimestre", nivel, "Manhã", professor, aulas);
            persistencia.incluir(turma);
            Feedback.sucesso(view, "Turma cadastrada!");
            limparCampos();
            if (aoSalvarCallback != null) {
                aoSalvarCallback.run();
            }
        } catch (PersistenciaException ex) {
            Feedback.erro(view, ex.getMessage());
        }
    }

    private void limparCampos() {
        view.getTxtNome().setText("");
        view.getTxtAno().setText("");
        view.getTxtdias().setText("");
        view.getCbNivelEscolar().setSelectedIndex(0);
        view.getCbProfessor().setSelectedIndex(0);
    }
}