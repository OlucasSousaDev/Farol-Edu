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
import model.Turma;
import persistencia.ConexaoBD;
import persistencia.PersistenciaException;
import persistencia.Turma.TurmaCRUD;

/**
 *
 * @author luc4s
 */
public class TurmaDAO implements TurmaCRUD {

    @Override
    public void incluir(Turma turma) throws PersistenciaException {
        // TODO code application logic here
        String sqlNextId = "SELECT COALESCE(MAX(idTurma), 0) + 1 FROM turma";
        String sql = "INSERT INTO turma (idTurma, nomeTurma, anoLetivo, bimestre, "
                   + "nivelEscolar, turno, quantidadesAulasBimestral) "
                   + "VALUES (?, ?, ?, ?, ?::nivelEnum, ?::turnoEnum, ?)";

        Connection conn = null;
        boolean autoCommitOriginal = true;

        try {
            conn = ConexaoBD.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            int idGerado = turma.getId();
            if (idGerado <= 0) {
                try (PreparedStatement st = conn.prepareStatement(sqlNextId);
                     ResultSet rs = st.executeQuery()) {
                    if (rs.next()) {
                        idGerado = rs.getInt(1);
                    }
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, idGerado);
                stmt.setString(2, turma.getNome());
                stmt.setInt(3, Integer.parseInt(turma.getAnoLetivo().trim()));
                stmt.setString(4, turma.getBimestre());
                stmt.setString(5, turma.getNivelEscolar().toUpperCase());
                stmt.setString(6, turma.getTurno().toUpperCase());
                stmt.setInt(7, turma.getQuantidadesAulasBimestral());
                stmt.executeUpdate();
            }

            turma.setId(idGerado);
            vincularProfessor(conn, idGerado, turma.getProfesorResponsavel());
            conn.commit();
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (Exception ignored) {
                }
            }
            throw new PersistenciaException("Erro ao incluir turma no banco: " + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(autoCommitOriginal);
                } catch (Exception ignored) {
                }
            }
        }
    }

    @Override
    public Turma consultar(int id) throws PersistenciaException {
        // TODO code application logic here
        String sql = "SELECT t.idTurma, t.nomeTurma, t.anoLetivo, t.bimestre, "
                   + "t.nivelEscolar, t.turno, t.quantidadesAulasBimestral, "
                   + "COALESCE(p.nomeProfessor, u.nomeUsuario, '') AS nomeProfessor "
                   + "FROM turma t "
                   + "LEFT JOIN responsavel r ON r.idTurma = t.idTurma "
                   + "LEFT JOIN usuario u ON u.idUsuario = r.idUsuario "
                   + "LEFT JOIN professor p ON p.idUsuario = u.idUsuario "
                   + "WHERE t.idTurma = ?";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return montarTurma(rs);
                    }
                }
            }
            return null;
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao consultar turma no banco: " + e.getMessage());
        }
    }

    @Override
    public void alterar(Turma turma) throws PersistenciaException {
        // TODO code application logic here
        String sql = "UPDATE turma SET nomeTurma = ?, anoLetivo = ?, bimestre = ?, "
                   + "nivelEscolar = ?::nivelEnum, turno = ?::turnoEnum, "
                   + "quantidadesAulasBimestral = ? WHERE idTurma = ?";

        Connection conn = null;
        boolean autoCommitOriginal = true;

        try {
            conn = ConexaoBD.getConexao();
            autoCommitOriginal = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, turma.getNome());
                stmt.setInt(2, Integer.parseInt(turma.getAnoLetivo().trim()));
                stmt.setString(3, turma.getBimestre());
                stmt.setString(4, turma.getNivelEscolar().toUpperCase());
                stmt.setString(5, turma.getTurno().toUpperCase());
                stmt.setInt(6, turma.getQuantidadesAulasBimestral());
                stmt.setInt(7, turma.getId());
                stmt.executeUpdate();
            }

            vincularProfessor(conn, turma.getId(), turma.getProfesorResponsavel());
            conn.commit();
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (Exception ignored) {
                }
            }
            throw new PersistenciaException("Erro ao alterar turma no banco: " + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(autoCommitOriginal);
                } catch (Exception ignored) {
                }
            }
        }
    }

    @Override
    public void excluir(int id) throws PersistenciaException {
        // TODO code application logic here
        String sql = "DELETE FROM turma WHERE idTurma = ?";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao excluir turma no banco: " + e.getMessage());
        }
    }

    @Override
    public List<Turma> listagem() throws PersistenciaException {
        // TODO code application logic here
        List<Turma> lista = new ArrayList<>();
        String sql = "SELECT t.idTurma, t.nomeTurma, t.anoLetivo, t.bimestre, "
                   + "t.nivelEscolar, t.turno, t.quantidadesAulasBimestral, "
                   + "COALESCE(p.nomeProfessor, u.nomeUsuario, '') AS nomeProfessor "
                   + "FROM turma t "
                   + "LEFT JOIN responsavel r ON r.idTurma = t.idTurma "
                   + "LEFT JOIN usuario u ON u.idUsuario = r.idUsuario "
                   + "LEFT JOIN professor p ON p.idUsuario = u.idUsuario "
                   + "ORDER BY t.nomeTurma";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarTurma(rs));
                }
            }
            return lista;
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao listar turmas do banco: " + e.getMessage());
        }
    }

    private void vincularProfessor(Connection conn, int idTurma, String nomeProfessor) throws Exception {
        // TODO code application logic here
        String deleteSql = "DELETE FROM responsavel WHERE idTurma = ?";
        try (PreparedStatement del = conn.prepareStatement(deleteSql)) {
            del.setInt(1, idTurma);
            del.executeUpdate();
        }

        if (nomeProfessor == null || nomeProfessor.trim().isEmpty()
                || "Selecione".equalsIgnoreCase(nomeProfessor.trim())) {
            return;
        }

        String findUsuarioSql = "SELECT u.idUsuario FROM usuario u "
                              + "LEFT JOIN professor p ON p.idUsuario = u.idUsuario "
                              + "WHERE LOWER(TRIM(COALESCE(p.nomeProfessor, u.nomeUsuario))) = LOWER(TRIM(?)) "
                              + "LIMIT 1";

        int idUsuario = -1;
        try (PreparedStatement sel = conn.prepareStatement(findUsuarioSql)) {
            sel.setString(1, nomeProfessor.trim());
            try (ResultSet rs = sel.executeQuery()) {
                if (rs.next()) {
                    idUsuario = rs.getInt("idUsuario");
                }
            }
        }

        if (idUsuario <= 0) {
            throw new Exception("Professor não encontrado na tabela usuario/professor: " + nomeProfessor.trim());
        }

        String insertRespSql = "INSERT INTO responsavel (idTurma, idUsuario) VALUES (?, ?) "
                             + "ON CONFLICT (idTurma, idUsuario) DO NOTHING";
        try (PreparedStatement ins = conn.prepareStatement(insertRespSql)) {
            ins.setInt(1, idTurma);
            ins.setInt(2, idUsuario);
            ins.executeUpdate();
        }
    }

    private Turma montarTurma(ResultSet rs) throws Exception {
        // TODO code application logic here
        String prof = rs.getString("nomeProfessor");
        if (prof == null) {
            prof = "";
        }

        return new Turma(
            rs.getString("nomeTurma"),
            String.valueOf(rs.getInt("anoLetivo")),
            rs.getString("bimestre"),
            rs.getString("nivelEscolar"),
            rs.getString("turno"),
            prof,
            rs.getInt("quantidadesAulasBimestral"),
            rs.getInt("idTurma")
        );
    }
}