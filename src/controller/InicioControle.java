/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import model.Aluno;
import model.Turma;
import persistencia.DAO.AlunoDAO;
import persistencia.DAO.TurmaDAO;
import persistencia.Feedback;
import persistencia.PersistenciaException;
import persistencia.SessaoUsuario;
import view.Principal.TelaInicio;

/**
 *
 * @author luc4s
 */
public class InicioControle {

    private static final Locale LOCALE_BR = Locale.forLanguageTag("pt-BR");
    private static final String[] BIMESTRES = {"1º bimestre", "2º bimestre", "3º bimestre", "4º bimestre"};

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
        int bimestresAvaliados = 0;

        try {
            List<Turma> turmas = SessaoUsuario.isProfessor()
                    ? turmaDAO.listagemPorProfessor(SessaoUsuario.getIdUsuarioLogado())
                    : turmaDAO.listagem();

            totalTurmas = turmas.size();
            Set<String> matriculasUnicas = new HashSet<>();

            for (Turma t : turmas) {
                for (String bim : BIMESTRES) {
                    List<Aluno> registros = alunoDAO.listagemPorTurmaEBimestre(t.getId(), bim);
                    for (Aluno a : registros) {
                        matriculasUnicas.add(a.getMatricula().trim());
                        if (a.getMediaBimestral() > 0.0) {
                            somaNotas += a.getMediaBimestral();
                            bimestresAvaliados++;
                        }
                    }
                }
            }

            totalAlunos = matriculasUnicas.size();
        } catch (PersistenciaException ex) {
            Feedback.erro(view, "Erro ao carregar indicadores do painel: " + ex.getMessage());
        }

        double mediaGeral = bimestresAvaliados > 0 ? (somaNotas / bimestresAvaliados) : 0.0;

        view.getLblTurmasAtivas().setText(String.valueOf(totalTurmas));
        view.getLblAlunosMatriculados().setText(String.valueOf(totalAlunos));
        view.getLblMediaGeral().setText(String.format(LOCALE_BR, "%.1f", mediaGeral));
    }
}