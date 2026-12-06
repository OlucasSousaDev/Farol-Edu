/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller.Turma;

import javax.swing.DefaultComboBoxModel;
import model.Turma;
import persistencia.DAO.TurmaDAO;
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
    private Runnable aoSalvarCallback;

    public CadastroTurmaControle(panelCadastroTurma view, TurmaCRUD persistencia) {
        this.view = view;
        this.persistencia = persistencia;
        carregarCombos();
        this.view.getBtnSalvar().addActionListener(e -> salvar());
    }

    public void setAoSalvarCallback(Runnable aoSalvarCallback) {
        this.aoSalvarCallback = aoSalvarCallback;
    }

    public void carregarCombos() {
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

    private void salvar() {
        if (SessaoUsuario.bloquearSeProfessor(view, "cadastrar turmas")) {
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
            Turma turma = new Turma(nome, ano, "1º bimestre", nivel, "MANHÃ", professor, aulas);
            persistencia.incluir(turma);
            Feedback.sucesso(view, "Turma cadastrada com sucesso!");
            limparCampos();
            if (aoSalvarCallback != null) {
                aoSalvarCallback.run();
            }
        } catch (Exception ex) {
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