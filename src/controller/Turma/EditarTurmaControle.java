/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller.Turma;

import javax.swing.DefaultComboBoxModel;
import model.Turma;
import persistencia.DAO.TurmaDAO;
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
    private Turma turmaAtual;
    private NavegacaoTurmaListener listener;

    public EditarTurmaControle(EditarTurma view, TurmaCRUD persistencia) {
        this.view = view;
        this.persistencia = persistencia;
        carregarCombos();

        this.view.getBtnSalvar().addActionListener(e -> salvar());
        this.view.getBtnSair().addActionListener(e -> {
            if (listener != null) {
                listener.aoVoltarParaTurmas();
            }
        });
    }

    public void setListener(NavegacaoTurmaListener listener) {
        this.listener = listener;
    }

    private void carregarCombos() {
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
            if (persistencia instanceof TurmaDAO dao) {
                for (String nomeProf : dao.listarNomesProfessores()) {
                    modeloProf.addElement(nomeProf);
                }
            }
        } catch (PersistenciaException ex) {
            Feedback.erro(view, "Não foi possível carregar os professores do banco: " + ex.getMessage());
        }
        view.getCbProfessor().setModel(modeloProf);
    }

    public void carregarTurma(Turma turma) {
        this.turmaAtual = turma;
        if (turma == null) {
            return;
        }
        carregarCombos();
        view.getTxtNome().setText(turma.getNome());
        view.getTxtAno().setText(turma.getAnoLetivo());
        view.getTxtdias().setText(String.valueOf(turma.getQuantidadesAulasBimestral()));
        view.getCbNivelEscolar().setSelectedItem(turma.getNivelEscolar());

        String prof = turma.getProfesorResponsavel();
        if (prof != null && !prof.isBlank()) {
            view.getCbProfessor().setSelectedItem(prof);
        } else {
            view.getCbProfessor().setSelectedIndex(0);
        }
    }

    private void salvar() {
        if (turmaAtual == null) {
            Feedback.erro(view, "Nenhuma turma selecionada para edição.");
            return;
        }

        String nome = view.getTxtNome().getText().trim();
        String ano = view.getTxtAno().getText().trim();
        String dias = view.getTxtdias().getText().trim();
        int idxNivel = view.getCbNivelEscolar().getSelectedIndex();
        int idxProf = view.getCbProfessor().getSelectedIndex();

        if (nome.isBlank() || ano.isBlank() || dias.isBlank() || idxNivel <= 0 || idxProf <= 0) {
            Feedback.aviso(view, "Preencha todos os campos e selecione o nível escolar e o professor.");
            return;
        }

        if (!ano.matches("\\d{4}")) {
            Feedback.erro(view, "Informe um ano letivo válido com 4 dígitos (ex: 2026).");
            return;
        }

        int aulas;
        try {
            aulas = Integer.parseInt(dias);
            if (aulas <= 0) {
                Feedback.erro(view, "A quantidade de aulas previstas deve ser maior que zero.");
                return;
            }
        } catch (NumberFormatException ex) {
            Feedback.erro(view, "Dias/aulas previstos deve ser um número inteiro.");
            return;
        }

        String nivel = view.getCbNivelEscolar().getSelectedItem().toString().trim();
        String professor = view.getCbProfessor().getSelectedItem().toString().trim();

        try {
            turmaAtual.setNome(nome);
            turmaAtual.setAnoLetivo(ano);
            turmaAtual.setNivelEscolar(nivel);
            turmaAtual.setProfesorResponsavel(professor);
            turmaAtual.setQuantidadesAulasBimestral(aulas);

            persistencia.alterar(turmaAtual);
            Feedback.sucesso(view, "Turma atualizada com sucesso!");
            if (listener != null) {
                listener.aoVoltarParaTurmas();
            }
        } catch (Exception ex) {
            Feedback.erro(view, ex.getMessage());
        }
    }
}