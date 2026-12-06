/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.Aluno;
import persistencia.Aluno.AlunoCRUD;
import persistencia.ConexaoBD;
import persistencia.PersistenciaException;

/**
 *
 * @author luc4s
 */
public class AlunoDAO implements AlunoCRUD {

    private static final String[] BIMESTRES = {
        "1º bimestre", "2º bimestre", "3º bimestre", "4º bimestre"
    };

    @Override
    public void incluir(Aluno aluno) throws PersistenciaException {
        String sql = "INSERT INTO aluno (matricula, nome, escolaridade, turno, nomeResponsavel, "
                   + "ocorrencia, frequencia, mediaBimestral, telefone, idTurma, bimestre) "
                   + "VALUES (?, ?, ?::nivelEnum, ?::turnoEnum, ?, ?, ?, ?, ?, ?, ?::bimestreEnum)";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                int mat = Integer.parseInt(aluno.getMatricula().trim());
                String nivel = aluno.getNivelEscolar().toUpperCase();
                String turno = aluno.getTurno().toUpperCase();

                for (int i = 0; i < BIMESTRES.length; i++) {
                    boolean isPrimeiro = (i == 0);
                    stmt.setInt(1, mat);
                    stmt.setString(2, aluno.getNomeCompleto());
                    stmt.setString(3, nivel);
                    stmt.setString(4, turno);
                    stmt.setString(5, aluno.getNomeResponsavel());
                    stmt.setString(6, isPrimeiro ? String.valueOf(aluno.getOcorrencias()) : "0");
                    stmt.setInt(7, isPrimeiro ? aluno.getFrquencia() : 0);
                    stmt.setDouble(8, isPrimeiro ? aluno.getMediaBimestral() : 0.0);
                    stmt.setString(9, aluno.getTelefone());
                    stmt.setInt(10, aluno.getIdTurma());
                    stmt.setString(11, BIMESTRES[i]);
                    stmt.executeUpdate();
                }
            }
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao incluir aluno no banco: " + e.getMessage());
        }
    }

    @Override
    public Aluno consultar(String matricula) throws PersistenciaException {
        String sql = "SELECT matricula, nome, escolaridade, turno, nomeResponsavel, "
                   + "ocorrencia, frequencia, mediaBimestral, telefone, idTurma, bimestre "
                   + "FROM aluno WHERE matricula = ? ORDER BY bimestre LIMIT 1";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, Integer.parseInt(matricula.trim()));
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return montarAluno(rs);
                    }
                }
            }
            return null;
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao consultar aluno no banco: " + e.getMessage());
        }
    }

    @Override
    public void alterar(Aluno aluno) throws PersistenciaException {
        String sqlBimestre = "UPDATE aluno SET escolaridade = ?::nivelEnum, turno = ?::turnoEnum, "
                           + "nomeResponsavel = ?, ocorrencia = ?, frequencia = ?, mediaBimestral = ?, "
                           + "telefone = ?, idTurma = ? "
                           + "WHERE matricula = ? AND bimestre = ?::bimestreEnum";

        String sqlNomeGeral = "UPDATE aluno SET nome = ? WHERE matricula = ?";

        try {
            Connection conn = ConexaoBD.getConexao();
            int mat = Integer.parseInt(aluno.getMatricula().trim());

            try (PreparedStatement stmt = conn.prepareStatement(sqlBimestre)) {
                stmt.setString(1, aluno.getNivelEscolar().toUpperCase());
                stmt.setString(2, aluno.getTurno().toUpperCase());
                stmt.setString(3, aluno.getNomeResponsavel());
                stmt.setString(4, String.valueOf(aluno.getOcorrencias()));
                stmt.setInt(5, aluno.getFrquencia());
                stmt.setDouble(6, aluno.getMediaBimestral());
                stmt.setString(7, aluno.getTelefone());
                stmt.setInt(8, aluno.getIdTurma());
                stmt.setInt(9, mat);
                stmt.setString(10, aluno.getBimestre());
                stmt.executeUpdate();
            }

            try (PreparedStatement stmtNome = conn.prepareStatement(sqlNomeGeral)) {
                stmtNome.setString(1, aluno.getNomeCompleto());
                stmtNome.setInt(2, mat);
                stmtNome.executeUpdate();
            }
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao alterar aluno no banco: " + e.getMessage());
        }
    }

    @Override
    public void excluir(String matricula) throws PersistenciaException {
        String sql = "DELETE FROM aluno WHERE matricula = ?";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, Integer.parseInt(matricula.trim()));
                stmt.executeUpdate();
            }
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao excluir aluno no banco: " + e.getMessage());
        }
    }

    @Override
    public List<Aluno> lista() throws PersistenciaException {
        List<Aluno> lista = new ArrayList<>();
        String sql = "SELECT matricula, nome, escolaridade, turno, nomeResponsavel, "
                   + "ocorrencia, frequencia, mediaBimestral, telefone, idTurma, bimestre "
                   + "FROM aluno ORDER BY nome, bimestre";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarAluno(rs));
                }
            }
            return lista;
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao listar alunos do banco: " + e.getMessage());
        }
    }

    @Override
    public List<Aluno> listagemPorTurma(int idTurma) throws PersistenciaException {
        List<Aluno> lista = new ArrayList<>();
        String sql = "SELECT matricula, nome, escolaridade, turno, nomeResponsavel, "
                   + "ocorrencia, frequencia, mediaBimestral, telefone, idTurma, bimestre "
                   + "FROM aluno WHERE idTurma = ? ORDER BY nome";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, idTurma);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        lista.add(montarAluno(rs));
                    }
                }
            }
            return lista;
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao listar alunos da turma: " + e.getMessage());
        }
    }

    public List<Aluno> listagemPorTurmaEBimestre(int idTurma, String bimestre) throws PersistenciaException {
        List<Aluno> lista = new ArrayList<>();
        String sql = "SELECT matricula, nome, escolaridade, turno, nomeResponsavel, "
                   + "ocorrencia, frequencia, mediaBimestral, telefone, idTurma, bimestre "
                   + "FROM aluno WHERE idTurma = ? AND bimestre = ?::bimestreEnum ORDER BY nome";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, idTurma);
                stmt.setString(2, bimestre);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        lista.add(montarAluno(rs));
                    }
                }
            }
            return lista;
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao filtrar alunos por bimestre: " + e.getMessage());
        }
    }

    private Aluno montarAluno(ResultSet rs) throws Exception {
        int qtdOcorrencias = 0;
        try {
            String oc = rs.getString("ocorrencia");
            if (oc != null) qtdOcorrencias = Integer.parseInt(oc.trim());
        } catch (NumberFormatException ignored) {
            qtdOcorrencias = 0;
        }

        return new Aluno(
            String.valueOf(rs.getInt("matricula")),
            rs.getString("nome"),
            rs.getString("escolaridade"),
            rs.getString("turno"),
            rs.getString("nomeResponsavel"),
            "",
            qtdOcorrencias,
            rs.getInt("frequencia"),
            rs.getDouble("mediaBimestral"),
            rs.getString("telefone"),
            rs.getInt("idTurma"),
            rs.getString("bimestre")
        );
    }
}