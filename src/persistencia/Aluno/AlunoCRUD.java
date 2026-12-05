/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package persistencia.Aluno;

import java.util.List;
import model.Aluno;
import persistencia.PersistenciaException;

/**
 *
 * @author luc4s
 */
public interface AlunoCRUD {
    void incluir(Aluno aluno) throws PersistenciaException;
    Aluno consultar(String matricula) throws PersistenciaException;
    void alterar(Aluno aluno) throws PersistenciaException;
    void excluir(String matricula) throws PersistenciaException;
    List<Aluno> lista() throws PersistenciaException;
    List<Aluno> listagemPorTurma(int idTurma) throws PersistenciaException;
}