/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import model.Aluno;
import model.Classificacao;
import model.Turma;

/**
 *
 * @author luc4s
 */
public class ClassificacaoService {

    private static final double QUEDA_BRUSCA_MINIMA = 1.5;

    private final Aluno aluno;
    private final Turma turma;
    private final Double mediaBimestreAnterior;
    private int numeroDeAlertas;

    public ClassificacaoService(Aluno aluno, Turma turma) {
        this(aluno, turma, null);
    }

    public ClassificacaoService(Aluno aluno, Turma turma, Double mediaBimestreAnterior) {
        this.aluno = aluno;
        this.turma = turma;
        this.mediaBimestreAnterior = mediaBimestreAnterior;
        this.numeroDeAlertas = 0;
    }

    public double calcularPercentualFrequencia() {
        int totalAulas = (turma != null) ? turma.getQuantidadesAulasBimestral() : 0;
        if (totalAulas <= 0) {
            return 0.0;
        }
        int presencas = aluno.getFrquencia();
        if (presencas < 0) {
            presencas = 0;
        }
        double percentual = ((double) presencas / totalAulas) * 100.0;
        return Math.min(percentual, 100.0);
    }

    public double calcularPercentualPorFaltas(int totalFaltas) {
        int totalAulas = (turma != null) ? turma.getQuantidadesAulasBimestral() : 0;
        if (totalAulas <= 0) {
            return 0.0;
        }
        int faltasValidas = Math.max(0, Math.min(totalFaltas, totalAulas));
        double percentual = ((double) (totalAulas - faltasValidas) / totalAulas) * 100.0;
        return Math.max(0.0, Math.min(percentual, 100.0));
    }

    public Classificacao classificar() {
        double media = aluno.getMediaBimestral();
        double freq = calcularPercentualFrequencia();
        int ocorrencias = aluno.getOcorrencias();
        numeroDeAlertas = 0;

        boolean critico = false;
        boolean alerta = false;

        if (media < 6.0) {
            critico = true;
            numeroDeAlertas += 2;
        } else if (media < 7.0) {
            boolean houveQuedaBrusca = (mediaBimestreAnterior != null)
                    && ((mediaBimestreAnterior - media) >= QUEDA_BRUSCA_MINIMA);
            if (houveQuedaBrusca) {
                alerta = true;
                numeroDeAlertas++;
            }
        }

        if (freq < 75.0) {
            critico = true;
            numeroDeAlertas += 2;
        } else if (freq < 80.0) {
            alerta = true;
            numeroDeAlertas++;
        }

        if (ocorrencias >= 2) {
            critico = true;
            numeroDeAlertas += ocorrencias;
        } else if (ocorrencias == 1) {
            alerta = true;
            numeroDeAlertas++;
        }

        if (critico) {
            return Classificacao.CRITICO;
        }
        if (alerta) {
            return Classificacao.ALERTA;
        }
        return Classificacao.NORMAL;
    }

    public int getNumeroDeAlertas() {
        return numeroDeAlertas;
    }
}