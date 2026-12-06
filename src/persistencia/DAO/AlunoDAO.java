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

    @Override
    public void incluir(Aluno aluno) throws PersistenciaException {
        String sqlAluno = "INSERT INTO aluno (matricula, nome, escolaridade, turno, nomeResponsavel, telefone, idTurma) "
                        + "VALUES (?, ?, ?::nivelEnum, ?::turnoEnum, ?, ?, ?)";

        try {
            Connection conn = ConexaoBD.getConexao();
            String mat = aluno.getMatricula().trim();
            String nivel = aluno.getNivelEscolar().toUpperCase();
            String turno = aluno.getTurno().toUpperCase();

            try (PreparedStatement stmt = conn.prepareStatement(sqlAluno)) {
                stmt.setString(1, mat);
                stmt.setString(2, aluno.getNomeCompleto());
                stmt.setString(3, nivel);
                stmt.setString(4, turno);
                stmt.setString(5, aluno.getNomeResponsavel());
                stmt.setString(6, aluno.getTelefone());
                stmt.setInt(7, aluno.getIdTurma());
                stmt.executeUpdate();
            }

            int bimestreNum = extrairNumeroBimestre(aluno.getBimestre());
            salvarMediaBimestral(conn, mat, bimestreNum, aluno.getMediaBimestral());
            salvarFrequenciaEOcorrencias(conn, mat, bimestreNum, aluno.getFrquencia(), aluno.getOcorrencias());
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao incluir aluno no banco: " + e.getMessage());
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
                        return montarAluno(conn, rs, 1, "1º bimestre");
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
        String sqlAluno = "UPDATE aluno SET nome = ?, escolaridade = ?::nivelEnum, turno = ?::turnoEnum, "
                        + "nomeResponsavel = ?, telefone = ?, idTurma = ? WHERE matricula = ?";

        try {
            Connection conn = ConexaoBD.getConexao();
            String mat = aluno.getMatricula().trim();
            String nivel = aluno.getNivelEscolar().toUpperCase();
            String turno = aluno.getTurno().toUpperCase();

            try (PreparedStatement stmt = conn.prepareStatement(sqlAluno)) {
                stmt.setString(1, aluno.getNomeCompleto());
                stmt.setString(2, nivel);
                stmt.setString(3, turno);
                stmt.setString(4, aluno.getNomeResponsavel());
                stmt.setString(5, aluno.getTelefone());
                stmt.setInt(6, aluno.getIdTurma());
                stmt.setString(7, mat);
                stmt.executeUpdate();
            }

            int bimestreNum = extrairNumeroBimestre(aluno.getBimestre());
            salvarMediaBimestral(conn, mat, bimestreNum, aluno.getMediaBimestral());
            salvarFrequenciaEOcorrencias(conn, mat, bimestreNum, aluno.getFrquencia(), aluno.getOcorrencias());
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
                stmt.setString(1, matricula.trim());
                stmt.executeUpdate();
            }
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
                    lista.add(montarAluno(conn, rs, 1, "1º bimestre"));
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
        String sql = "SELECT matricula, nome, escolaridade, turno, nomeResponsavel, telefone, idTurma "
                   + "FROM aluno WHERE idTurma = ? ORDER BY nome";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, idTurma);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        lista.add(montarAluno(conn, rs, 1, "1º bimestre"));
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
        String sql = "SELECT matricula, nome, escolaridade, turno, nomeResponsavel, telefone, idTurma "
                   + "FROM aluno WHERE idTurma = ? ORDER BY nome";
        int bimestreNum = extrairNumeroBimestre(bimestre);

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, idTurma);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        lista.add(montarAluno(conn, rs, bimestreNum, bimestre));
                    }
                }
            }
            return lista;
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao filtrar alunos por bimestre: " + e.getMessage());
        }
    }

    private Aluno montarAluno(Connection conn, ResultSet rs, int bimestreNum, String bimestreLabel) throws Exception {
        String mat = rs.getString("matricula");
        int frequencia = buscarFrequencia(conn, mat, bimestreNum);
        int ocorrencias = buscarQtdOcorrencias(conn, mat, bimestreNum);
        double media = buscarMediaBimestral(conn, mat, bimestreNum);

        return new Aluno(
            mat,
            rs.getString("nome"),
            rs.getString("escolaridade"),
            rs.getString("turno"),
            rs.getString("nomeResponsavel"),
            "",
            ocorrencias,
            frequencia,
            media,
            rs.getString("telefone"),
            rs.getInt("idTurma"),
            bimestreLabel
        );
    }

    private double buscarMediaBimestral(Connection conn, String matricula, int bimestre) throws Exception {
        String sql = "SELECT valorMedia FROM media_bimestral WHERE matricula = ? AND bimestre = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, matricula);
            stmt.setInt(2, bimestre);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("valorMedia");
                }
            }
        }
        return 0.0;
    }

    private void salvarMediaBimestral(Connection conn, String matricula, int bimestre, double media) throws Exception {
        String sql = "INSERT INTO media_bimestral (matricula, bimestre, valorMedia) VALUES (?, ?, ?) "
                   + "ON CONFLICT (matricula, bimestre) DO UPDATE SET valorMedia = EXCLUDED.valorMedia";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, matricula);
            stmt.setInt(2, bimestre);
            stmt.setDouble(3, media);
            stmt.executeUpdate();
        }
    }

    private int buscarFrequencia(Connection conn, String matricula, int bimestre) throws Exception {
        String sql = "SELECT statusPresenca FROM frequencia WHERE matricula = ? AND bimestre = ? ORDER BY idFrequencia DESC LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, matricula);
            stmt.setInt(2, bimestre);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    try {
                        return Integer.parseInt(rs.getString("statusPresenca").trim());
                    } catch (NumberFormatException ignored) {
                        return 0;
                    }
                }
            }
        }
        return 0;
    }

    private int buscarQtdOcorrencias(Connection conn, String matricula, int bimestre) throws Exception {
        String sql = "SELECT COUNT(*) FROM ocorrencia WHERE matricula = ? AND bimestre = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, matricula);
            stmt.setInt(2, bimestre);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private void salvarFrequenciaEOcorrencias(Connection conn, String matricula, int bimestre, int frequencia, int ocorrencias) throws Exception {
        String deleteFreq = "DELETE FROM frequencia WHERE matricula = ? AND bimestre = ?";
        try (PreparedStatement stmt = conn.prepareStatement(deleteFreq)) {
            stmt.setString(1, matricula);
            stmt.setInt(2, bimestre);
            stmt.executeUpdate();
        }

        String insertFreq = "INSERT INTO frequencia (matricula, statusPresenca, bimestre) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(insertFreq)) {
            stmt.setString(1, matricula);
            stmt.setString(2, String.valueOf(frequencia));
            stmt.setInt(3, bimestre);
            stmt.executeUpdate();
        }

        int atual = buscarQtdOcorrencias(conn, matricula, bimestre);
        if (ocorrencias < atual) {
            String deleteOcor = "DELETE FROM ocorrencia WHERE matricula = ? AND bimestre = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteOcor)) {
                stmt.setString(1, matricula);
                stmt.setInt(2, bimestre);
                stmt.executeUpdate();
            }
            atual = 0;
        }

        if (ocorrencias > atual) {
            String insertOcor = "INSERT INTO ocorrencia (matricula, bimestre, descricao) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertOcor)) {
                for (int i = atual; i < ocorrencias; i++) {
                    stmt.setString(1, matricula);
                    stmt.setInt(2, bimestre);
                    stmt.setString(3, "Ocorrência registrada");
                    stmt.executeUpdate();
                }
            }
        }
    }

    private int extrairNumeroBimestre(String bimestre) {
        if (bimestre == null || bimestre.isBlank()) {
            return 1;
        }
        for (int i = 0; i < bimestre.length(); i++) {
            char c = bimestre.charAt(i);
            if (Character.isDigit(c)) {
                int num = Character.getNumericValue(c);
                if (num >= 1 && num <= 4) {
                    return num;
                }
            }
        }
        return 1;
    }
}