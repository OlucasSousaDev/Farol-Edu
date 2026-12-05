/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package persistencia.Listener;

import model.Turma;

/**
 *
 * @author luc4s
 */
public interface NavegacaoTurmaListener {
    void aoCadastrarAluno(Turma turma);
    void aoEditar(Turma turma);
    void aoAnalisar(Turma turma);
    void aoVoltarParaTurmas();
    public void aoExcluir();
}
