/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author luc4s
 */
public class Turma {
    private String nome;
    private String anoLetivo;
    private String bimestre;
    private String nivelEscolar;
    private String turno;
    private String profesorResponsavel;
    private int quantidadesAulasBimestral;
    private int id;

    
    
    public Turma(String nome, String anoLetivo,
            String bimestre, String nivelEscolar,
            String turno, String profesorResponsavel,
            int quantidadesAulasBimestral, int id) {
        this.nome = nome;
        this.anoLetivo = anoLetivo;
        this.bimestre = bimestre;
        this.nivelEscolar = nivelEscolar;
        this.turno = turno;
        this.profesorResponsavel = profesorResponsavel;
        this.quantidadesAulasBimestral=quantidadesAulasBimestral;
        this.id=id;
    }
    public Turma(String nome, String anoLetivo, String bimestre, String nivelEscolar,
             String turno, String profesorResponsavel, int quantidadesAulasBimestral) {
    this(nome, anoLetivo, bimestre, nivelEscolar, turno, profesorResponsavel,
         quantidadesAulasBimestral, 0);
}
    
    public String getNome() {
        return nome;
    }

    public String getAnoLetivo() {
        return anoLetivo;
    }

    public String getBimestre() {
        return bimestre;
    }

    public String getNivelEscolar() {
        return nivelEscolar;
    }

    public String getTurno() {
        return turno;
    }

    public String getProfesorResponsavel() {
        return profesorResponsavel;
    }
    public int getQuantidadesAulasBimestral(){
        return quantidadesAulasBimestral;
    }
    public int getId(){
        return id;
    }

    

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setAnoLetivo(String anoLetivo) {
        this.anoLetivo = anoLetivo;
    }

    public void setBimestre(String bimestre) {
        this.bimestre = bimestre;
    }

    public void setNivelEscolar(String nivelEscolar) {
        this.nivelEscolar = nivelEscolar;
    }

    public void setTurno(String turno) {
        this.turno = turno;
    }

    public void setProfesorResponsavel(String profesorResponsavel) {
        this.profesorResponsavel = profesorResponsavel;
    }
    public void setQuantidadesAulasBimestral(int quantidadesAulasBimestral){
    this.quantidadesAulasBimestral=quantidadesAulasBimestral;
    }
    public void setId(int id){
    this.id=id;
    }
    
    
    
    
    
    
    
}
