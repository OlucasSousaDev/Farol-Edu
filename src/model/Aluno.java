/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author luc4s
 */
public class Aluno {
    private String matricula;
    private String nomeCompleto;
    private String nivelEscolar;
    private String turno;
    private String nomeResponsavel;
    private String situacaoEmpregaticia;
    private int ocorrencias;
    private int frquencia;
    private double mediaBimestral;
    private String telefone;
    private int idTurma;

    public Aluno( String matricula, String nomeCompleto,
            String nivelEscolar, String turno, String nomeResponsavel,
            String situacaoEmpregaticia, int ocorrencias, int frquencia,
            double mediaBimestral,String telefone, int idTurma) {
    
        this.matricula = matricula;
        this.nomeCompleto = nomeCompleto;
        this.nivelEscolar = nivelEscolar;
        this.turno = turno;
        this.nomeResponsavel = nomeResponsavel;
        this.situacaoEmpregaticia = situacaoEmpregaticia;
        this.ocorrencias = ocorrencias;
        this.frquencia = frquencia;
        this.mediaBimestral=mediaBimestral;
        this.telefone=telefone;
        this.idTurma=idTurma;
    }
    public Aluno(String matricula, String nomeCompleto, String nivelEscolar, String turno,
             String nomeResponsavel, String situacaoEmpregaticia, int ocorrencias,
             int frquencia, double mediaBimestral) {
    this(matricula, nomeCompleto, nivelEscolar, turno, nomeResponsavel,
         situacaoEmpregaticia, ocorrencias, frquencia, mediaBimestral, "", 0);
}
    

    public String getMatricula() {
        return matricula;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getNivelEscolar() {
        return nivelEscolar;
    }

    public String getTurno() {
        return turno;
    }

    public String getNomeResponsavel() {
        return nomeResponsavel;
    }

    public String getSituacaoEmpregaticia() {
        return situacaoEmpregaticia;
    }

    public int getOcorrencias() {
        return ocorrencias;
    }

    public int getFrquencia() {
        return frquencia;
    }
    public double getMediaBimestral(){
        return mediaBimestral;
    }
    public String getTelefone(){
        return telefone;
    }
    public int getIdTurma(){
        return idTurma;
    }
    
    

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public void setNomeCompleto(String nomeCompleto) {
        this.nomeCompleto = nomeCompleto;
    }

    public void setNivelEscolar(String nivelEscolar) {
        this.nivelEscolar = nivelEscolar;
    }

    public void setTurno(String turno) {
        this.turno = turno;
    }

    public void setNomeResponsavel(String nomeResponsavel) {
        this.nomeResponsavel = nomeResponsavel;
    }

    public void setSituacaoEmpregaticia(String situacaoEmpregaticia) {
        this.situacaoEmpregaticia = situacaoEmpregaticia;
    }

    public void setOcorrencias(int ocorrencias) {
        this.ocorrencias = ocorrencias;
    }

    public void setFrquencia(int frquencia) {
        this.frquencia = frquencia;
    }
    public void setMediaBimestral(double mediaBimestral){
        this.mediaBimestral=mediaBimestral;
    }
    public void setTelefone(String telefone){
        this.telefone=telefone;
    }
    public void setIdTurma(int idTurma){
        this.idTurma=idTurma;
    }
    
    
    
}
