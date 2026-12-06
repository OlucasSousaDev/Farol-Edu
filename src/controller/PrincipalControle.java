/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import controller.Aluno.AlunosTurmaControle;
import controller.Aluno.CadastroAlunoControle;
import controller.Aluno.EditarAlunoControle;
import controller.Turma.CadastroTurmaControle;
import controller.Turma.EditarTurmaControle;
import java.awt.CardLayout;
import javax.swing.JPanel;
import model.Aluno;
import model.Turma;
import persistencia.DAO.TurmaDAO;
import persistencia.Listener.MenuListener;
import persistencia.Listener.NavegacaoAlunoListener;
import persistencia.Listener.NavegacaoTurmaListener;
import persistencia.SessaoUsuario;
import view.Aluno.EditarAluno;
import view.Aluno.panelCadastroAluno;
import view.Principal.TelaInicio;
import view.Principal.panelPrincipal;
import view.Turma.AnaliseTurma;
import view.Turma.EditarTurma;
import view.Turma.alunosTurma;
import view.Turma.panelCadastroTurma;
import view.Turma.panelTurmas;

/**
 *
 * @author Eryck
 */
public class PrincipalControle {

    private final panelPrincipal view;
    private final JPanel painelConteudo;

    private TelaInicio painelInicio;
    private panelCadastroTurma painelCadastroTurma;
    private CadastroTurmaControle cadastroTurmaControle;
    private panelTurmas painelTurmas;

    private EditarTurma painelEditarTurma;
    private EditarTurmaControle editarTurmaControle;

    private panelCadastroAluno painelCadastroAluno;
    private CadastroAlunoControle cadastroAlunoControle;

    private alunosTurma painelAlunosTurma;
    private AlunosTurmaControle alunosTurmaControle;

    private EditarAluno painelEditarAluno;
    private EditarAlunoControle editarAlunoControle;

    private NavegacaoTurmaListener navegacaoTurma;
    private NavegacaoAlunoListener navegacaoAluno;

    public PrincipalControle(panelPrincipal view) {
        this.view = view;
        this.painelConteudo = view.getPainelConteudo();
        inicializar();
    }

    private void inicializar() {
        painelConteudo.setLayout(new CardLayout());

        configurarListeners();

        recriarTela("inicio");
        recriarTela("cadastrarTurmas");
        recriarTela("turmas");

        painelEditarTurma = new EditarTurma();
        editarTurmaControle = new EditarTurmaControle(painelEditarTurma, new TurmaDAO());
        editarTurmaControle.setListener(navegacaoTurma);
        painelConteudo.add(painelEditarTurma, "editarTurma");

        painelConteudo.add(new AnaliseTurma(), "Analise");

        painelCadastroAluno = new panelCadastroAluno();
        cadastroAlunoControle = new CadastroAlunoControle(painelCadastroAluno);
        cadastroAlunoControle.setListener(navegacaoTurma);
        painelConteudo.add(painelCadastroAluno, "cadastrarAluno");

        painelAlunosTurma = new alunosTurma();
        alunosTurmaControle = new AlunosTurmaControle(painelAlunosTurma);
        alunosTurmaControle.setListener(navegacaoAluno);
        painelConteudo.add(painelAlunosTurma, "alunosTurma");

        painelEditarAluno = new EditarAluno();
        editarAlunoControle = new EditarAlunoControle(painelEditarAluno);
        editarAlunoControle.setListener(navegacaoAluno);
        painelConteudo.add(painelEditarAluno, "editarAluno");

        view.getMenuLateral().setMenuListener(new MenuListener() {
            @Override
            public void aoNavegar(String tela) {
                if ("cadastrarTurmas".equals(tela)
                        && SessaoUsuario.bloquearSeProfessor(view, "cadastrar turmas")) {
                    return;
                }
                recriarTela(tela);
                mostrarTela(tela);
            }
        });
    }

    private void configurarListeners() {
        navegacaoTurma = new NavegacaoTurmaListener() {
            @Override
            public void aoCadastrarAluno(Turma turma) {
                if (SessaoUsuario.bloquearSeProfessor(view, "cadastrar alunos")) {
                    return;
                }
                cadastroAlunoControle.carregarTurma(turma);
                mostrarTela("cadastrarAluno");
            }

            @Override
            public void aoEditar(Turma turma) {
                if (SessaoUsuario.bloquearSeProfessor(view, "editar ou excluir turmas")) {
                    return;
                }
                editarTurmaControle.carregarTurma(turma);
                mostrarTela("editarTurma");
            }

            @Override
            public void aoAnalisar(Turma turma) {
                alunosTurmaControle.carregarTurma(turma);
                mostrarTela("alunosTurma");
            }

            @Override
            public void aoVoltarParaTurmas() {
                recriarTela("turmas");
                mostrarTela("turmas");
            }

            @Override
            public void aoExcluir() {
                recriarTela("inicio");
            }
        };

        navegacaoAluno = new NavegacaoAlunoListener() {
            @Override
            public void aoEditarAluno(Aluno aluno, Turma turma) {
                editarAlunoControle.carregarAluno(aluno, turma);
                mostrarTela("editarAluno");
            }

            @Override
            public void aoVoltarParaAlunosTurma(Turma turma) {
                alunosTurmaControle.carregarTurma(turma);
                mostrarTela("alunosTurma");
            }

            @Override
            public void aoVoltarParaTurmas() {
                recriarTela("turmas");
                mostrarTela("turmas");
            }
        };
    }

    public void abrirAlunosDaTurma(Turma turma) {
        alunosTurmaControle.carregarTurma(turma);
        mostrarTela("alunosTurma");
    }

    public void recriarTela(String tela) {
        if ("inicio".equals(tela)) {
            if (painelInicio != null) {
                painelConteudo.remove(painelInicio);
            }
            painelInicio = new TelaInicio();
            painelInicio.setListener(navegacaoTurma);
            painelConteudo.add(painelInicio, "inicio");
        } else if ("turmas".equals(tela)) {
            if (painelTurmas != null) {
                painelConteudo.remove(painelTurmas);
            }
            painelTurmas = new panelTurmas();
            painelTurmas.setListener(navegacaoTurma);
            painelConteudo.add(painelTurmas, "turmas");
        } else if ("cadastrarTurmas".equals(tela)) {
            if (painelCadastroTurma != null) {
                painelConteudo.remove(painelCadastroTurma);
            }
            painelCadastroTurma = new panelCadastroTurma();
            cadastroTurmaControle = new CadastroTurmaControle(painelCadastroTurma, new TurmaDAO());
            cadastroTurmaControle.setAoSalvarCallback(() -> {
                recriarTela("turmas");
                recriarTela("inicio");
                mostrarTela("turmas");
            });
            painelConteudo.add(painelCadastroTurma, "cadastrarTurmas");
        }
    }

    public void mostrarTela(String nome) {
        CardLayout cl = (CardLayout) painelConteudo.getLayout();
        cl.show(painelConteudo, nome);
    }
}