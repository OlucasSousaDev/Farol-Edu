/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package persistencia.DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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

    @Override
    public void incluir(Aluno aluno) throws PersistenciaException {
        String sql = "INSERT INTO aluno (matricula, nome, escolaridade, turno, nomeResponsavel, telefone, idTurma) "
                   + "VALUES (?, ?, ?::nivelEnum, ?::turnoEnum, ?, ?, ?)";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = ConexaoBD.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, aluno.getMatricula().trim());
                stmt.setString(2, aluno.getNomeCompleto().trim());
                stmt.setString(3, aluno.getNivelEscolar().toUpperCase());
                stmt.setString(4, aluno.getTurno().toUpperCase());
                stmt.setString(5, aluno.getNomeResponsavel());
                stmt.setString(6, aluno.getTelefone());
                stmt.setInt(7, aluno.getIdTurma());
                stmt.executeUpdate();
            }

            if (aluno.getMediaBimestral() > 0.0 || aluno.getFrquencia() > 0 || aluno.getOcorrencias() > 0) {
                atualizarRegistrosBimestre(conn, aluno);
            }

            conn.commit();
        } catch (SQLException e) {
            rollbackSilencioso(conn);
            if ("23505".equals(e.getSQLState())) {
                throw new PersistenciaException("Já existe um aluno cadastrado com a matrícula " + aluno.getMatricula() + ".");
            }
            if ("23503".equals(e.getSQLState())) {
                throw new PersistenciaException("A turma selecionada não foi encontrada no banco de dados.");
            }
            throw new PersistenciaException("Erro ao incluir aluno no banco: " + e.getMessage());
        } catch (Exception e) {
            rollbackSilencioso(conn);
            throw new PersistenciaException("Erro ao incluir aluno no banco: " + e.getMessage());
        } finally {
            restaurarAutoCommit(conn, autoCommitOriginal);
        }
    }

    @Override
    public Aluno consultar(String matricula) throws PersistenciaException {
        String sql = "SELECT matricula, nome, escolaridade, turno, nomeResponsavel, telefone, idTurma "
                   + "FROM aluno WHERE matricula = ?";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, matricula.trim());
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
        String sql = "UPDATE aluno SET nome = ?, escolaridade = ?::nivelEnum, turno = ?::turnoEnum, "
                   + "nomeResponsavel = ?, telefone = ?, idTurma = ? WHERE matricula = ?";

        Connection conn = null;
        boolean autoCommitOriginal = true;
        try {
            conn = ConexaoBD.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, aluno.getNomeCompleto().trim());
                stmt.setString(2, aluno.getNivelEscolar().toUpperCase());
                stmt.setString(3, aluno.getTurno().toUpperCase());
                stmt.setString(4, aluno.getNomeResponsavel());
                stmt.setString(5, aluno.getTelefone());
                stmt.setInt(6, aluno.getIdTurma());
                stmt.setString(7, aluno.getMatricula().trim());

                int linhas = stmt.executeUpdate();
                if (linhas == 0) {
                    throw new PersistenciaException("Nenhum aluno encontrado com a matrícula " + aluno.getMatricula() + ".");
                }
            }

            atualizarRegistrosBimestre(conn, aluno);
            conn.commit();
        } catch (PersistenciaException e) {
            rollbackSilencioso(conn);
            throw e;
        } catch (Exception e) {
            rollbackSilencioso(conn);
            throw new PersistenciaException("Erro ao alterar aluno no banco: " + e.getMessage());
        } finally {
            restaurarAutoCommit(conn, autoCommitOriginal);
        }
    }

    @Override
    public void excluir(String matricula) throws PersistenciaException {
        String sql = "DELETE FROM aluno WHERE matricula = ?";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, matricula.trim());
                int linhas = stmt.executeUpdate();
                if (linhas == 0) {
                    throw new PersistenciaException("Aluno não encontrado para exclusão.");
                }
            }
        } catch (PersistenciaException e) {
            throw e;
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao excluir aluno no banco: " + e.getMessage());
        }
    }

    @Override
    public List<Aluno> lista() throws PersistenciaException {
        List<Aluno> lista = new ArrayList<>();
        String sql = "SELECT matricula, nome, escolaridade, turno, nomeResponsavel, telefone, idTurma "
                   + "FROM aluno ORDER BY nome";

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
        return listagemPorTurmaEBimestre(idTurma, "1º bimestre");
    }

    public List<Aluno> listagemPorTurmaEBimestre(int idTurma, String bimestre) throws PersistenciaException {
        List<Aluno> lista = new ArrayList<>();
        int numBimestre = extrairNumeroBimestre(bimestre);

        String sql = "SELECT a.matricula, a.nome, a.escolaridade, a.turno, a.nomeResponsavel, a.telefone, a.idTurma, "
                   + "COALESCE((SELECT AVG(av.nota) FROM avaliacao av WHERE av.matricula = a.matricula AND av.bimestre = ?), 0.0) AS mediaBimestral, "
                   + "COALESCE((SELECT COUNT(*) FROM frequencia f WHERE f.matricula = a.matricula AND f.bimestre = ? AND f.statusPresenca IN ('Presente', 'Justificada')), 0) AS presencas, "
                   + "COALESCE((SELECT COUNT(*) FROM ocorrencia o WHERE o.matricula = a.matricula AND o.bimestre = ?), 0) AS qtdOcorrencias "
                   + "FROM aluno a WHERE a.idTurma = ? ORDER BY a.nome";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, numBimestre);
                stmt.setInt(2, numBimestre);
                stmt.setInt(3, numBimestre);
                stmt.setInt(4, idTurma);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        lista.add(new Aluno(
                            rs.getString("matricula"),
                            rs.getString("nome"),
                            rs.getString("escolaridade"),
                            rs.getString("turno"),
                            rs.getString("nomeResponsavel"),
                            "",
                            rs.getInt("qtdOcorrencias"),
                            rs.getInt("presencas"),
                            rs.getDouble("mediaBimestral"),
                            rs.getString("telefone"),
                            rs.getInt("idTurma"),
                            bimestre
                        ));
                    }
                }
            }
            return lista;
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao listar alunos por bimestre: " + e.getMessage());
        }
    }

    private void atualizarRegistrosBimestre(Connection conn, Aluno aluno) throws SQLException {
        String mat = aluno.getMatricula().trim();
        int bim = extrairNumeroBimestre(aluno.getBimestre());

        try (PreparedStatement delAv = conn.prepareStatement("DELETE FROM avaliacao WHERE matricula = ? AND bimestre = ?")) {
            delAv.setString(1, mat);
            delAv.setInt(2, bim);
            delAv.executeUpdate();
        }
        try (PreparedStatement insAv = conn.prepareStatement(
                "INSERT INTO avaliacao (matricula, identificador, nota, bimestre, entregaTrabalho) VALUES (?, ?, ?, ?, 'S')")) {
            insAv.setString(1, mat);
            insAv.setString(2, "Média " + bim + "º Bimestre");
            insAv.setDouble(3, aluno.getMediaBimestral());
            insAv.setInt(4, bim);
            insAv.executeUpdate();
        }

        try (PreparedStatement delFreq = conn.prepareStatement("DELETE FROM frequencia WHERE matricula = ? AND bimestre = ?")) {
            delFreq.setString(1, mat);
            delFreq.setInt(2, bim);
            delFreq.executeUpdate();
        }
        int presencas = Math.max(0, aluno.getFrquencia());
        if (presencas > 0) {
            try (PreparedStatement insFreq = conn.prepareStatement(
                    "INSERT INTO frequencia (matricula, statusPresenca, bimestre) VALUES (?, 'Presente', ?)")) {
                for (int i = 0; i < presencas; i++) {
                    insFreq.setString(1, mat);
                    insFreq.setInt(2, bim);
                    insFreq.addBatch();
                }
                insFreq.executeBatch();
            }
        }

        try (PreparedStatement delOc = conn.prepareStatement("DELETE FROM ocorrencia WHERE matricula = ? AND bimestre = ?")) {
            delOc.setString(1, mat);
            delOc.setInt(2, bim);
            delOc.executeUpdate();
        }
        int ocorrencias = Math.max(0, aluno.getOcorrencias());
        if (ocorrencias > 0) {
            try (PreparedStatement insOc = conn.prepareStatement(
                    "INSERT INTO ocorrencia (matricula, bimestre, descricao) VALUES (?, ?, ?)")) {
                for (int i = 1; i <= ocorrencias; i++) {
                    insOc.setString(1, mat);
                    insOc.setInt(2, bim);
                    insOc.setString(3, "Ocorrência #" + i + " (" + bim + "º bimestre)");
                    insOc.addBatch();
                }
                insOc.executeBatch();
            }
        }
    }

    private int extrairNumeroBimestre(String bimestre) {
        if (bimestre == null) {
            return 1;
        }
        String digitos = bimestre.replaceAll("\\D+", "");
        if (digitos.isEmpty()) {
            return 1;
        }
        int num = Integer.parseInt(digitos);
        return (num >= 1 && num <= 4) ? num : 1;
    }

    private void rollbackSilencioso(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void restaurarAutoCommit(Connection conn, boolean autoCommitOriginal) {
        if (conn != null) {
            try {
                conn.setAutoCommit(autoCommitOriginal);
            } catch (SQLException ignored) {
            }
        }
    }

    private Aluno montarAluno(ResultSet rs) throws SQLException {
        return new Aluno(
            rs.getString("matricula"),
            rs.getString("nome"),
            rs.getString("escolaridade"),
            rs.getString("turno"),
            rs.getString("nomeResponsavel"),
            "",
            0,
            0,
            0.0,
            rs.getString("telefone"),
            rs.getInt("idTurma"),
            "1º bimestre"
        );
    }
}