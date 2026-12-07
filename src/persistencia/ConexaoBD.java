/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author luc4s
 */
public class ConexaoBD {

    private static final String DRIVER  = "org.postgresql.Driver";
    private static final String URL     = "jdbc:postgresql://localhost:5432/FarolEdu";
    private static final String USUARIO = "postgres";
    private static final String SENHA = "1234";

    private static Connection conexao = null;

    private ConexaoBD() {
    }

    /**
     * @return conexão ativa com o PostgreSQL
     * @throws Exception caso falhe o driver ou os dados de acesso
     */
    public static Connection getConexao() throws Exception {
        try {
            if (conexao == null || conexao.isClosed()) {
                Class.forName(DRIVER);
                conexao = DriverManager.getConnection(URL, USUARIO, SENHA);
            }
        } catch (ClassNotFoundException erro) {
            throw new Exception("Erro no Driver do Banco: " + erro.getMessage());
        } catch (SQLException erro) {
            throw new Exception("Erro de Dados do Banco: " + erro.getMessage());
        }
        return conexao;
    }
    
}