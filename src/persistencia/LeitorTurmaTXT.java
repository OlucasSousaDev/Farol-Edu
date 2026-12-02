/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import model.Turma;


/**
 *
 * @author loren
 */
public class LeitorTurmaTXT {

    public List<Turma> listar() throws Exception {
        List<Turma> lista = new ArrayList<>();
        File arquivo = new File(TurmaTXT.ARQUIVO);
        if (!arquivo.exists()) {
            return lista;
        }
        try (BufferedReader leitor = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                String[] p = linha.split(";", -1);
                if (p.length == 8) {
                lista.add(new Turma(p[1], p[2], p[3], p[4], p[5], p[6],
                Integer.parseInt(p[7].trim()), Integer.parseInt(p[0].trim())));
                }
            }
        }
        return lista;
    }
}
