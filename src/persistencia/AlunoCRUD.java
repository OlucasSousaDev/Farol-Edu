/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package persistencia;

import java.util.List;
import model.Aluno;

/**
 *
 * @author luc4s
 */
public interface AlunoCRUD {
    void incluir(Aluno aluno) throws PersistenciaException;
    Aluno consultar(int id) throws PersistenciaException;
    void alterar(Aluno aluno) throws PersistenciaException;
    void excluir(int id) throws PersistenciaException;
    List <Aluno> lista() throws PersistenciaException;
    List <Aluno> listagemPorTurma(int idTurma) throws PersistenciaException;
   
}
