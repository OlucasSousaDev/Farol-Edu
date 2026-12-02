/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;

/**
 *
 * @author Aluno
 */
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import model.Turma;
public class TurmaTXT {
    public static final String ARQUIVO = "TurmaTXT.txt";

    public void incluir(Turma t) throws IOException {
    t.setId(proximoId());                                  
    try (FileWriter escritor = new FileWriter(ARQUIVO, true)) {
        escritor.write(t.getId() + ";" + t.getNome() + ";" + t.getAnoLetivo() + ";"  
                + t.getBimestre() + ";" + t.getNivelEscolar() + ";" + t.getTurno() + ";"
                + t.getProfesorResponsavel() + ";" + t.getQuantidadesAulasBimestral() + "\n");
    }
    }
    private int proximoId() throws IOException {
    File arquivo = new File(ARQUIVO);
    if (!arquivo.exists()) {
        return 1;
    }
    int maior = 0;
    try (BufferedReader leitor = new BufferedReader(new FileReader(arquivo))) {
        String linha;
        while ((linha = leitor.readLine()) != null) {
            try {
                maior = Math.max(maior, Integer.parseInt(linha.split(";", -1)[0].trim()));
            } catch (NumberFormatException ex) {
             
            }
        }
    }
    return maior + 1;
}
}