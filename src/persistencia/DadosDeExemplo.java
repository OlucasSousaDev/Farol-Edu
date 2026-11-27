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
        lista.add(new Aluno("2024001", "Ana Souza Lima", "Médio", "Manhã",
                            "Carla Lima", "Desempregado", 0, 38, 8.5));
        lista.add(new Aluno("2024002", "Bruno Alves Costa", "Médio", "Manhã",
                            "Paulo Costa", "Empregado", 4, 28, 5.0));
        lista.add(new Aluno("2024003", "Carla Mendes", "Médio", "Tarde",
                            "Rita Mendes", "Desempregado", 1, 33, 6.5));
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
        lista.add(new Professor("marcos", "1234", "Marcos Ribeiro"));
        lista.add(new Professor("helena", "1234", "Helena Duarte"));
        return lista;
    }

    public static List<Secretaria> secretarias() {
        List<Secretaria> lista = new ArrayList<>();
        lista.add(new Secretaria("secretaria", "1234"));
        return lista;
    }
   
}