/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package persistencia;

import java.util.List;
import model.Turma;

/**
 *
 * @author luc4s
 */
public interface TurmaCRUD {
    
   void incluir(Turma turma) throws PersistenciaException;
   void consultar(int id) throws PersistenciaException;
   void alterar(Turma turma) throws PersistenciaException;
   void excluir(int id) throws PersistenciaException;
   List<Turma> listagem() throws PersistenciaException;
   
}
