/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import model.Turma;
import persistencia.Feedback;
import persistencia.TurmaTXT;
import view.panelCadastroTurma;
import javax.swing.DefaultComboBoxModel;
import model.Professor;
import persistencia.DadosDeExemplo;

/**
 *
 * @author loren
 */
public class CadastroTurmaControle {

    private final panelCadastroTurma view;
    private final TurmaTXT persistencia;
public CadastroTurmaControle(panelCadastroTurma view, TurmaTXT persistencia) {
        this.view = view;
        this.persistencia = persistencia;
        carregarProfessor();
        view.getBtnSalvar().addActionListener(e -> salvar());
        }
        private void carregarProfessor(){
        DefaultComboBoxModel<String> modelo=    new DefaultComboBoxModel<>();
        modelo.addElement("Selecione");
        for (Professor p : DadosDeExemplo.professores()) {
        modelo.addElement(p.getNome());
        }
        view.getCbProfessor().setModel(modelo);                                                                                                                                                                                                                                                                                                                                                 
        }
        private void salvar() {
        String nome = view.getTxtNome().getText().trim();
        String ano = view.getTxtAno().getText().trim();
        String dias = view.getTxtdias().getText().trim();
        String nivel = ((String) view.getCbNivelEscolar().getSelectedItem()).trim();
        String professor = ((String) view.getCbProfessor().getSelectedItem()).trim();

        if (nome.isBlank() || ano.isBlank() || dias.isBlank()
        || nivel.equals("Selecione") || professor.equals("Selecione")) {Feedback.aviso(view, "Preencha todos os campos.");
        return;
        }
        try {                                                                                                                                                                                                                                                                                                                                                                                                                   
            int aulas = Integer.parseInt(dias);
            persistencia.incluir(new Turma(nome, ano, "", nivel, "", professor, aulas));
            Feedback.sucesso(view, "Turma cadastrada!");
        } catch (NumberFormatException ex) {
            Feedback.erro(view, "Dias previstos deve ser um número.");
        } catch (java.io.IOException ex) {
            Feedback.erro(view, "Erro ao gravar o arquivo: " + ex.getMessage());
        }
    }
}
