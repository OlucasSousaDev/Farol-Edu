/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;


import java.util.List;
import model.Turma;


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
