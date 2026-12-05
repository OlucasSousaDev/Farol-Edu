/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia.Aluno;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.Aluno;
import persistencia.PersistenciaException;

/**
 *
 * @author Eryck
 */
public class AlunoTXT implements AlunoCRUD {

    private static final String ARQUIVO = "AlunoTXT.txt";

    @Override
    public void incluir(Aluno aluno) throws PersistenciaException {
        if (consultar(aluno.getMatricula()) != null) {
            throw new PersistenciaException("Já existe um aluno cadastrado com essa matrícula.");
        }
        try (FileWriter escritor = new FileWriter(ARQUIVO, true)) {
            escritor.write(formatarLinha(aluno) + System.lineSeparator());
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao incluir aluno: " + e.getMessage());
        }
    }

    @Override
    public Aluno consultar(String matricula) throws PersistenciaException {
        for (Aluno a : lista()) {
            if (a.getMatricula().equalsIgnoreCase(matricula)) {
                return a;
            }
        }
        return null;
    }

    @Override
    public void alterar(Aluno alunoAtualizado) throws PersistenciaException {
        List<Aluno> alunos = lista();
        boolean encontrado = false;

        for (int i = 0; i < alunos.size(); i++) {
            if (alunos.get(i).getMatricula().equalsIgnoreCase(alunoAtualizado.getMatricula())) {
                alunos.set(i, alunoAtualizado);
                encontrado = true;
                break;
            }
        }

        if (!encontrado) {
            throw new PersistenciaException("Aluno não encontrado para alteração.");
        }

        reescreverArquivo(alunos);
    }

    @Override
    public void excluir(String matricula) throws PersistenciaException {
        List<Aluno> alunos = lista();
        boolean removido = false;

        for (int i = 0; i < alunos.size(); i++) {
            if (alunos.get(i).getMatricula().equalsIgnoreCase(matricula)) {
                alunos.remove(i);
                removido = true;
                break;
            }
        }

        if (!removido) {
            throw new PersistenciaException("Aluno não encontrado para exclusão.");
        }

        reescreverArquivo(alunos);
    }

    @Override
    public List<Aluno> lista() throws PersistenciaException {
        List<Aluno> alunos = new ArrayList<>();
        File arquivo = new File(ARQUIVO);

        if (!arquivo.exists()) {
            return alunos;
        }

        try (BufferedReader leitor = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] p = linha.split(";", -1);
                if (p.length >= 10) {
                    Aluno a = new Aluno(
                        p[0].trim(),
                        p[1].trim(),
                        p[2].trim(),
                        p[3].trim(),
                        p[4].trim(),
                        "",
                        Integer.parseInt(p[5].trim()),
                        Integer.parseInt(p[6].trim()),
                        Double.parseDouble(p[7].trim()),
                        p[8].trim(),
                        Integer.parseInt(p[9].trim())
                    );
                    alunos.add(a);
                }
            }
        } catch (IOException | NumberFormatException e) {
            throw new PersistenciaException("Erro ao ler alunos: " + e.getMessage());
        }

        return alunos;
    }

    @Override
    public List<Aluno> listagemPorTurma(int idTurma) throws PersistenciaException {
        List<Aluno> filtrados = new ArrayList<>();
        for (Aluno a : lista()) {
            if (a.getIdTurma() == idTurma) {
                filtrados.add(a);
            }
        }
        return filtrados;
    }

    private void reescreverArquivo(List<Aluno> alunos) throws PersistenciaException {
        try (FileWriter escritor = new FileWriter(ARQUIVO, false)) {
            for (Aluno a : alunos) {
                escritor.write(formatarLinha(a) + System.lineSeparator());
            }
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao gravar arquivo de alunos: " + e.getMessage());
        }
    }

    private String formatarLinha(Aluno a) {
        return a.getMatricula() + ";" + a.getNomeCompleto() + ";" + a.getNivelEscolar() + ";"
             + a.getTurno() + ";" + a.getNomeResponsavel() + ";" + a.getOcorrencias() + ";"
             + a.getFrquencia() + ";" + a.getMediaBimestral() + ";" + a.getTelefone() + ";"
             + a.getIdTurma();
    }
}