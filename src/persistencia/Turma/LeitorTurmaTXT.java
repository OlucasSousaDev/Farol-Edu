/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia.Turma;


import persistencia.Turma.TurmaCRUD;
import persistencia.Turma.TurmaTXT;
import java.util.List;
import model.Turma;
import persistencia.PersistenciaException;


/**
 *
 * @author loren
 */
public class LeitorTurmaTXT {

    private final TurmaCRUD persistencia = new TurmaTXT();

    public List<Turma> listar() throws PersistenciaException {
        return persistencia.listagem();
    }
}
