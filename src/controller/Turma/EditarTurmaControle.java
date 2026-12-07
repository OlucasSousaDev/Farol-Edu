/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller.Turma;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.DefaultComboBoxModel;
import model.Professor;
import model.Turma;
import persistencia.DAO.ProfessorDAO;
import persistencia.Feedback;
import persistencia.Listener.NavegacaoTurmaListener;
import persistencia.PersistenciaException;
import persistencia.Turma.TurmaCRUD;
import view.Turma.EditarTurma;

/**
 *
 * @author Eryck
 */
public class EditarTurmaControle {

    private final EditarTurma view;
    private final TurmaCRUD persistencia;
    private final ProfessorDAO professorDAO;
    private Turma turmaAtual;
    private NavegacaoTurmaListener listener;

    public EditarTurmaControle(EditarTurma view, TurmaCRUD persistencia) {
        // TODO code application logic here
        this.view = view;
        this.persistencia = persistencia;
        this.professorDAO = new ProfessorDAO();
        carregarCombos();

        this.view.getBtnSalvar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                salvar();
            }
        });

        this.view.getBtnSair().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (listener != null) {
                    listener.aoVoltarParaTurmas();
                }
            }
        });
    }

    public void setListener(NavegacaoTurmaListener listener) {
        // TODO code application logic here
        this.listener = listener;
    }

    private void carregarCombos() {
        // TODO code application logic here
        DefaultComboBoxModel<String> modeloNivel = new DefaultComboBoxModel<>();
        modeloNivel.addElement("Selecione");
        modeloNivel.addElement("ENSINO FUNDAMENTAL 1");
        modeloNivel.addElement("ENSINO FUNDAMENTAL 2");
        modeloNivel.addElement("ENSINO MÉDIO");
        modeloNivel.addElement("EJA");
        view.getCbNivelEscolar().setModel(modeloNivel);

        DefaultComboBoxModel<String> modeloProf = new DefaultComboBoxModel<>();
        modeloProf.addElement("Selecione");
        try {
            for (Professor p : professorDAO.listar()) {
                modeloProf.addElement(p.getNome());
            }
        } catch (Exception ex) {
            Feedback.erro(view, "Erro ao carregar professores: " + ex.getMessage());
        }
        view.getCbProfessor().setModel(modeloProf);
    }

    public void carregarTurma(Turma turma) {
        // TODO code application logic here
        this.turmaAtual = turma;
        if (turma == null) {
            return;
        }
        view.getTxtNome().setText(turma.getNome());
        view.getTxtAno().setText(turma.getAnoLetivo());
        view.getTxtdias().setText(String.valueOf(turma.getQuantidadesAulasBimestral()));
        view.getCbNivelEscolar().setSelectedItem(turma.getNivelEscolar());
        view.getCbProfessor().setSelectedItem(turma.getProfesorResponsavel());
    }

    private void salvar() {
        // TODO code application logic here
        if (turmaAtual == null) {
            Feedback.erro(view, "Nenhuma turma selecionada para edição.");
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
            turmaAtual.setNome(nome);
            turmaAtual.setAnoLetivo(ano);
            turmaAtual.setNivelEscolar(nivel);
            turmaAtual.setProfesorResponsavel(professor);
            turmaAtual.setQuantidadesAulasBimestral(aulas);

            persistencia.alterar(turmaAtual);
            Feedback.sucesso(view, "Turma atualizada!");
            if (listener != null) {
                listener.aoVoltarParaTurmas();
            }
        } catch (PersistenciaException ex) {
            Feedback.erro(view, ex.getMessage());
        }
    }
}