package persistencia.Listener;

import model.Aluno;
import model.Turma;

public interface NavegacaoAlunoListener {
    void aoEditarAluno(Aluno aluno, Turma turma);
    void aoVoltarParaAlunosTurma(Turma turma);
    void aoVoltarParaTurmas();
}