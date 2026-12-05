/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package persistencia.Turma;

import java.util.List;
import model.Turma;
import persistencia.PersistenciaException;

/**
 *
 * @author luc4s
 */
public interface TurmaCRUD {
    public void incluir(Turma turma) throws PersistenciaException;
    public Turma consultar(int id) throws PersistenciaException;
    public void alterar(Turma turma) throws PersistenciaException;
    public void excluir(int id) throws PersistenciaException;
    public List<Turma> listagem() throws PersistenciaException;
}
