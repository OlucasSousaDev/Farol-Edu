package controller;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import model.Turma;
import persistencia.Feedback;
import persistencia.LeitorTurmaTXT;
import view.panelTurmas;

public class TurmasControle {

    private final panelTurmas painel;
    private final LeitorTurmaTXT leitor;
    private final List<Turma> turmas = new ArrayList<>();

    public TurmasControle(panelTurmas painel, LeitorTurmaTXT leitor) {
        this.painel = painel;
        this.leitor = leitor;
        carregar();
    }

    public void carregar() {
        try {
            DefaultTableModel modelo = (DefaultTableModel) painel.getTabelaTurmas().getModel();
            modelo.setRowCount(0);
            turmas.clear();
            for (Turma t : leitor.listar()) {
                modelo.addRow(new Object[]{t.getNome(), t.getAnoLetivo(), t.getNivelEscolar(), t.getProfesorResponsavel()});
                turmas.add(t);
            }
        } catch (Exception ex) {
            Feedback.erro(painel, "Erro ao ler turmas: " + ex.getMessage());
        }
    }

   
    public Turma getTurmaDaLinha(int linha) {
        if (linha < 0 || linha >= turmas.size()) {
            return null;
        }
        return turmas.get(linha);
    }
}