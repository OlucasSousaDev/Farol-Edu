package controller;

import javax.swing.table.DefaultTableModel;
import model.Turma;
import persistencia.Feedback;
import persistencia.LeitorTurmaTXT;

import view.panelTurmas;

  public class TurmasControle {

    private final panelTurmas painel;
    private final LeitorTurmaTXT leitor;

    public TurmasControle(panelTurmas painel, LeitorTurmaTXT leitor) {
        this.painel = painel;
        this.leitor = leitor;
        carregar();
    }

    private void carregar() {
        try {
            DefaultTableModel modelo = (DefaultTableModel) painel.getTabelaTurmas().getModel();
            modelo.setRowCount(0);
            for (Turma t : leitor.listar()) {
               modelo.addRow(new Object[]{t.getNome(), t.getAnoLetivo(), t.getNivelEscolar(), t.getProfesorResponsavel()});
            }
        } catch (Exception ex) {
            Feedback.erro(painel, "Erro ao ler turmas: " + ex.getMessage());
        }
    }
}