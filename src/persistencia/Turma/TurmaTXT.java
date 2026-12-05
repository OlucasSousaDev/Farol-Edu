/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia.Turma;

/**
 *
 * @author Aluno
 */
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.Turma;
import persistencia.PersistenciaException;
    
public class TurmaTXT implements TurmaCRUD {

    private static final String ARQUIVO = "TurmaTXT.txt";

    @Override
    public void incluir(Turma t) throws PersistenciaException {
        try {
            t.setId(proximoId());
            try (FileWriter escritor = new FileWriter(ARQUIVO, true)) {
                escritor.write(formatarLinha(t) + System.lineSeparator());
            }
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao incluir turma: " + e.getMessage());
        }
    }

    @Override
    public Turma consultar(int id) throws PersistenciaException {
        for (Turma t : listagem()) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }

    @Override
    public void alterar(Turma turmaAtualizada) throws PersistenciaException {
        List<Turma> lista = listagem();
        boolean encontrada = false;

        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId() == turmaAtualizada.getId()) {
                lista.set(i, turmaAtualizada);
                encontrada = true;
                break;
            }
        }

        if (!encontrada) {
            throw new PersistenciaException("Turma não encontrada para alteração.");
        }

        reescreverArquivo(lista);
    }

    @Override
    public void excluir(int id) throws PersistenciaException {
        List<Turma> lista = listagem();
        boolean removida = lista.removeIf(t -> t.getId() == id);

        if (!removida) {
            throw new PersistenciaException("Turma não encontrada para exclusão.");
        }

        reescreverArquivo(lista);
    }

    @Override
    public List<Turma> listagem() throws PersistenciaException {
        List<Turma> lista = new ArrayList<>();
        File arquivo = new File(ARQUIVO);

        if (!arquivo.exists()) {
            return lista;
        }

        try (BufferedReader leitor = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] p = linha.split(";", -1);
                if (p.length >= 8) {
                    Turma t = new Turma(
                        p[1].trim(), p[2].trim(),p[3].trim(),p[4].trim(),p[5].trim(),
                        p[6].trim(),
                        Integer.parseInt(p[7].trim()),
                        Integer.parseInt(p[0].trim())
                    );
                    lista.add(t);
                }
            }
        } catch (IOException | NumberFormatException e) {
            throw new PersistenciaException("Erro ao ler turmas: " + e.getMessage());
        }

        return lista;
    }

    private void reescreverArquivo(List<Turma> lista) throws PersistenciaException {
        try (FileWriter escritor = new FileWriter(ARQUIVO, false)) {
            for (Turma t : lista) {
                escritor.write(formatarLinha(t) + System.lineSeparator());
            }
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao gravar arquivo de turmas: " + e.getMessage());
        }
    }

    private String formatarLinha(Turma t) {
        return t.getId() + ";"+ t.getNome() + ";"+ t.getAnoLetivo() + ";"+ t.getBimestre() + ";"+ t.getNivelEscolar() + ";"
            + t.getTurno() + ";"+ t.getProfesorResponsavel() + ";"+ t.getQuantidadesAulasBimestral();
    }

    private int proximoId() throws PersistenciaException {
        int maior = 0;
        for (Turma t : listagem()) {
            maior = Math.max(maior, t.getId());
        }
        return maior + 1;
    }
}