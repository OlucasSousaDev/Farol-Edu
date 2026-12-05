/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import model.Aluno;
import model.Turma;

/**
 *
 * @author luc4s
 */
public class ClassificacaoService {

    private final Aluno aluno;
    private final Turma turma;
    private final double media;
    private final int frequencia;
    private final int ocorrencias;
    private int numeroDeAlertas;

    public ClassificacaoService(Aluno aluno, Turma turma) {
        this.aluno = aluno;
        this.turma = turma;
        this.media = aluno.getMediaBimestral();
        this.frequencia = aluno.getFrquencia();
        this.ocorrencias = aluno.getOcorrencias();
        this.numeroDeAlertas = 0;
    }

    public double calcularPercentualFrequencia() {
        int totalAulas = (turma != null) ? turma.getQuantidadesAulasBimestral() : 0;
        if (totalAulas <= 0) {
            return frequencia;
        }
        return ((double) frequencia / totalAulas) * 100.0;
    }

    public String classificacao() {
        double freq = calcularPercentualFrequencia();
        numeroDeAlertas = 0;

        if (media < 6.0) {
            numeroDeAlertas++;
        }
        if (freq < 75.0) {
            numeroDeAlertas++;
        }

        numeroDeAlertas += ocorrencias;

        if (numeroDeAlertas == 0) {
            return "<html><font color='green'><b>Normal</b></font></html>";
        } else if (numeroDeAlertas == 1) {
            return "<html><font color='orange'><b>Alerta</b></font></html>";
        } else {
            return "<html><font color='red'><b>Crítico</b></font></html>";
        }
    }

    public int getNumeroDeAlertas() {
        return numeroDeAlertas;
    }
}