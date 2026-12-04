/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia;

import com.sun.jdi.connect.spi.Connection;

/**
 *
 * @author luc4s
 */
public class ConexaoBD {
    private static final String DRIVER   = "";
    private static final String URL      ="";
    private static final String USUARIO  = "";
    private static final String SENHA    = "";
    
     private static final Connection conexao = null;
     
      private ConexaoBD() {}
      
     @return
     @throws
     public static Connection getConexao() throws Exception {
       try {
           if (conexao == null || conexao.isClosed()) {
                Class.forName(DRIVER);                                   // carrega o driver
                conexao = DriverManager.getConnection(URL, USUARIO, SENHA);
            }
        } catch (ClassNotFoundException erro) {
            // JAR do driver não foi adicionado em Libraries
            throw new Exception("Erro no Drive do Banco: " + erro.getMessage());
        } catch (SQLException erro) {
            // usuário, senha, porta ou nome do banco incorretos
            throw new Exception("Erro de Dados do Banco: " + erro.getMessage());
        }
        return conexao;
    }
}
