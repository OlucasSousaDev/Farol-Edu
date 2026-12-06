/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import java.util.List;
import model.Aluno;
import model.Turma;
import persistencia.DAO.AlunoDAO;
import persistencia.DAO.TurmaDAO;
import persistencia.Feedback;
import persistencia.PersistenciaException;
import view.Principal.TelaInicio;

/**
 *
 * @author luc4s
 */
public class InicioControle {

    private final TelaInicio view;
    private final TurmaDAO turmaDAO;
    private final AlunoDAO alunoDAO;

    public InicioControle(TelaInicio view) {
        this.view = view;
        this.turmaDAO = new TurmaDAO();
        this.alunoDAO = new AlunoDAO();
    }

    public void carregarDashboard() {
        int totalTurmas = 0;
        int totalAlunos = 0;
        double somaNotas = 0.0;

        try {
            List<Turma> turmas = turmaDAO.listagem();
            List<Aluno> alunos = alunoDAO.lista();

            totalTurmas = turmas.size();
            totalAlunos = alunos.size();

            for (Aluno a : alunos) {
                somaNotas += a.getMediaBimestral();
            }
        } catch (PersistenciaException ex) {
            Feedback.erro(view, "Erro ao carregar indicadores: " + ex.getMessage());
        }

        double mediaGeral = totalAlunos > 0 ? (somaNotas / totalAlunos) : 0.0;

        view.getLblTurmasAtivas().setText(String.valueOf(totalTurmas));
        view.getLblAlunosMatriculados().setText(String.valueOf(totalAlunos));
        view.getLblMediaGeral().setText(String.format("%.1f", mediaGeral));
        view.revalidate();
        view.repaint();
    }
}