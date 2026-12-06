/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller.Turma;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import model.Turma;
import persistencia.DAO.TurmaDAO;
import persistencia.Feedback;
import persistencia.Listener.NavegacaoTurmaListener;
import persistencia.PersistenciaException;
import persistencia.SessaoUsuario;
import persistencia.Turma.TurmaCRUD;
import view.Turma.panelTurmas;

/**
 *
 * @author Eryck
 */
public class TurmasControle {

    private final List<Turma> turmas = new ArrayList<>();
    private final panelTurmas painel;
    private final TurmaCRUD persistencia;
    private NavegacaoTurmaListener listener;

    public TurmasControle(panelTurmas painel, TurmaCRUD persistencia) {
        this.painel = painel;
        this.persistencia = persistencia;
        carregar();
    }

    public void setListener(NavegacaoTurmaListener listener) {
        this.listener = listener;
    }

    public void carregar() {
        DefaultTableModel modelo = (DefaultTableModel) painel.getTabelaTurmas().getModel();
        modelo.setRowCount(0);
        turmas.clear();

        try {
            List<Turma> resultado;
            if (SessaoUsuario.isProfessor() && persistencia instanceof TurmaDAO dao) {
                resultado = dao.listagemPorProfessor(SessaoUsuario.getIdUsuarioLogado());
            } else {
                resultado = persistencia.listagem();
            }

            for (Turma t : resultado) {
                modelo.addRow(new Object[]{
                    t.getNome(),
                    t.getAnoLetivo(),
                    t.getNivelEscolar(),
                    t.getProfesorResponsavel()
                });
                turmas.add(t);
            }
        } catch (PersistenciaException ex) {
            Feedback.erro(painel, ex.getMessage());
        }
    }

    private Turma obterTurmaSelecionada() {
        int linha = painel.getTabelaTurmas().getSelectedRow();
        if (linha < 0 || linha >= turmas.size()) {
            Feedback.aviso(painel, "Selecione uma turma.");
            return null;
        }
        return turmas.get(linha);
    }

    public void editarSelecionada() {
        if (SessaoUsuario.bloquearSeProfessor(painel, "editar turmas")) {
            return;
        }
        Turma turma = obterTurmaSelecionada();
        if (turma != null && listener != null) {
            listener.aoEditar(turma);
        }
    }

    public void analisarSelecionada() {
        Turma turma = obterTurmaSelecionada();
        if (turma != null && listener != null) {
            listener.aoAnalisar(turma);
        }
    }

    public void cadastrarAlunoNaSelecionada() {
        if (SessaoUsuario.bloquearSeProfessor(painel, "cadastrar alunos")) {
            return;
        }
        Turma turma = obterTurmaSelecionada();
        if (turma != null && listener != null) {
            listener.aoCadastrarAluno(turma);
        }
    }

    public void excluirSelecionada() {
        if (SessaoUsuario.bloquearSeProfessor(painel, "excluir turmas")) {
            return;
        }
        Turma turma = obterTurmaSelecionada();
        if (turma == null) {
            return;
        }

        if (Feedback.confirmar(painel, "Deseja excluir a turma " + turma.getNome() + "?")) {
            try {
                persistencia.excluir(turma.getId());
                carregar();
                Feedback.sucesso(painel, "Turma excluída!");
                if (listener != null) {
                    listener.aoExcluir();
                }
            } catch (PersistenciaException ex) {
                Feedback.erro(painel, ex.getMessage());
            }
        }
    }
}