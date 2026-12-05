    /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import java.util.List;
import model.Aluno;
import model.Turma;
import persistencia.Aluno.AlunoTXT;
import persistencia.PersistenciaException;
import persistencia.Turma.TurmaTXT;
import view.Principal.TelaInicio;

/**
 *
 * @author luc4s
 */
public class InicioControle {

    private final TelaInicio view;
    private final TurmaTXT turmaTXT;
    private final AlunoTXT alunoTXT;

    public InicioControle(TelaInicio view) {
        this.view = view;
        this.turmaTXT = new TurmaTXT();
        this.alunoTXT = new AlunoTXT();
    }

    public void carregarDashboard() {
        int totalTurmas = 0;
        int totalAlunos = 0;
        double somaNotas = 0.0;

        try {
            List<Turma> turmas = turmaTXT.listagem();
            List<Aluno> alunos = alunoTXT.lista();

            totalTurmas = turmas.size();
            totalAlunos = alunos.size();

            for (Aluno a : alunos) {
                somaNotas += a.getMediaBimestral();
            }
        } catch (PersistenciaException ex) {
        }

        double mediaGeral = totalAlunos > 0 ? (somaNotas / totalAlunos) : 0.0;

        view.getLblTurmasAtivas().setText(String.valueOf(totalTurmas));
        view.getLblAlunosMatriculados().setText(String.valueOf(totalAlunos));
        view.getLblMediaGeral().setText(String.format("%.1f", mediaGeral));
    }
}