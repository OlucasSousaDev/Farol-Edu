/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;

/**
 *
 * @author Aluno
 */
import controller.CadastroTurmaControle;
import java.io.FileWriter;
import java.io.IOException;
public class TurmaTXT {

    public void incluir(String nome, String ano, int diasPrevistos, String nivel) throws IOException {
        try (FileWriter fw = new FileWriter("TurmaTXT.txt", true)) {
            fw.write(nome + ";" + ano + ";" + diasPrevistos + ";" + nivel + "\n");
        }
    }
}