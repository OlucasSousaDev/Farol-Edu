package persistencia;

import java.util.ArrayList;
import java.util.List;
import model.Aluno;
import model.Professor;
import model.Secretaria;
import model.Turma;


public class DadosDeExemplo {

 public static List<Aluno> alunos() {
    List<Aluno> lista = new ArrayList<>();

    Aluno a1 = new Aluno("2024001", "Ana Souza Lima", 8.5, 38, 1);

    Aluno a2 = new Aluno("2024002", "Bruno Alves Costa", 5.0, 28, 1);
    a2.setOcorrencias(4);

    Aluno a3 = new Aluno("2024003", "Carla Mendes", 6.5, 33, 2);
    a3.setOcorrencias(1);

    lista.add(a1);
    lista.add(a2);
    lista.add(a3);
    return lista;
}

    public static List<Turma> turmas() {
        List<Turma> lista = new ArrayList<>();
        lista.add(new Turma("1º A", "2026", "4º bimestre", "Médio", "Manhã",
                            "Marcos Ribeiro", 40));
        lista.add(new Turma("1º B", "2026", "4º bimestre", "Médio", "Tarde",
                            "Helena Duarte", 40));
        return lista;
    }

    public static List<Professor> professores() {
        List<Professor> lista = new ArrayList<>();
        lista.add(new Professor("marcos@prof158", "1234", "Marcos Ribeiro"));
        lista.add(new Professor("helena@prof159", "1234", "Helena Duarte"));
        return lista;
    }

    public static List<Secretaria> secretarias() {
        List<Secretaria> lista = new ArrayList<>();
        lista.add(new Secretaria("secretaria", "1234"));
        return lista;
    }
   
}