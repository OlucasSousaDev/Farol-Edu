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
    private int ocorrencias;
    private int frequencia;
    private double mediaBimestral;
    private int idTurma;

public Aluno(String matricula, String nomeCompleto, double mediaBimestral,
             int frquencia, int idTurma) {
    this.matricula = matricula;
    this.nomeCompleto = nomeCompleto;
    this.mediaBimestral = mediaBimestral;
    this.frequencia = frquencia;
    this.idTurma = idTurma;
    this.ocorrencias = 0;
}
    

    public String getMatricula() {
        return matricula;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

  
    

    public int getOcorrencias() {
        return ocorrencias;
    }

    public int getFrequencia() {
        return frequencia;
    }
    public double getMediaBimestral(){
        return mediaBimestral;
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

    public void setOcorrencias(int ocorrencias) {
        this.ocorrencias = ocorrencias;
    }

    public void setFrequencia(int frquencia) {
        this.frequencia = frequencia;
    }
    public void setMediaBimestral(double mediaBimestral){
        this.mediaBimestral=mediaBimestral;
    }
  
    public void setIdTurma(int idTurma){
        this.idTurma=idTurma;
    }
    
    
    
}
