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
        String sqlNextId = "SELECT COALESCE(MAX(idTurma), 0) + 1 FROM turma";
        String sql = "INSERT INTO turma (idTurma, nomeTurma, anoLetivo, bimestre, "
                   + "nivelEscolar, turno, quantidadesAulasBimestral) "
                   + "VALUES (?, ?, ?, ?, ?::nivelEnum, ?::turnoEnum, ?)";

        Connection conn = null;
        try {
            conn = ConexaoBD.getConexao();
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
                stmt.setString(2, turma.getNome().trim());
                stmt.setInt(3, Integer.parseInt(turma.getAnoLetivo().trim()));
                stmt.setString(4, turma.getBimestre().trim());
                stmt.setString(5, turma.getNivelEscolar().trim().toUpperCase());
                stmt.setString(6, turma.getTurno().trim().toUpperCase());
                stmt.setInt(7, turma.getQuantidadesAulasBimestral());
                stmt.executeUpdate();
            }

            turma.setId(idGerado);
            vincularProfessor(conn, idGerado, turma.getProfesorResponsavel());
            conn.commit();
        } catch (PersistenciaException e) {
            rollbackSilencioso(conn);
            throw e;
        } catch (SQLException e) {
            rollbackSilencioso(conn);
            if ("23505".equals(e.getSQLState())) {
                throw new PersistenciaException("Já existe uma turma cadastrada com este identificador.");
            }
            throw new PersistenciaException("Erro SQL ao incluir turma: " + e.getMessage());
        } catch (Exception e) {
            rollbackSilencioso(conn);
            throw new PersistenciaException("Erro ao incluir turma no banco: " + e.getMessage());
        } finally {
            restaurarAutoCommit(conn);
        }
    }

    @Override
    public Turma consultar(int id) throws PersistenciaException {
        String sql = "SELECT t.idTurma, t.nomeTurma, t.anoLetivo, t.bimestre, "
                   + "t.nivelEscolar, t.turno, t.quantidadesAulasBimestral, "
                   + "COALESCE(p.nomeProfessor, '') AS nomeProfessor "
                   + "FROM turma t "
                   + "LEFT JOIN responsavel r ON r.idTurma = t.idTurma "
                   + "LEFT JOIN professor p ON p.idUsuario = r.idUsuario "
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
        String sql = "UPDATE turma SET nomeTurma = ?, anoLetivo = ?, bimestre = ?, "
                   + "nivelEscolar = ?::nivelEnum, turno = ?::turnoEnum, "
                   + "quantidadesAulasBimestral = ? WHERE idTurma = ?";

        Connection conn = null;
        try {
            conn = ConexaoBD.getConexao();
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, turma.getNome().trim());
                stmt.setInt(2, Integer.parseInt(turma.getAnoLetivo().trim()));
                stmt.setString(3, turma.getBimestre().trim());
                stmt.setString(4, turma.getNivelEscolar().trim().toUpperCase());
                stmt.setString(5, turma.getTurno().trim().toUpperCase());
                stmt.setInt(6, turma.getQuantidadesAulasBimestral());
                stmt.setInt(7, turma.getId());

                int linhas = stmt.executeUpdate();
                if (linhas == 0) {
                    throw new PersistenciaException("Nenhuma turma encontrada para atualização.");
                }
            }

            vincularProfessor(conn, turma.getId(), turma.getProfesorResponsavel());
            conn.commit();
        } catch (PersistenciaException e) {
            rollbackSilencioso(conn);
            throw e;
        } catch (Exception e) {
            rollbackSilencioso(conn);
            throw new PersistenciaException("Erro ao alterar turma no banco: " + e.getMessage());
        } finally {
            restaurarAutoCommit(conn);
        }
    }

    @Override
    public void excluir(int id) throws PersistenciaException {
        String sql = "DELETE FROM turma WHERE idTurma = ?";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                int linhas = stmt.executeUpdate();
                if (linhas == 0) {
                    throw new PersistenciaException("Turma não encontrada para exclusão.");
                }
            }
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new PersistenciaException("Não é possível excluir esta turma porque existem registros vinculados a ela.");
            }
            throw new PersistenciaException("Erro ao excluir turma no banco: " + e.getMessage());
        } catch (PersistenciaException e) {
            throw e;
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao excluir turma no banco: " + e.getMessage());
        }
    }

    @Override
    public List<Turma> listagem() throws PersistenciaException {
        List<Turma> lista = new ArrayList<>();
        String sql = "SELECT t.idTurma, t.nomeTurma, t.anoLetivo, t.bimestre, "
                   + "t.nivelEscolar, t.turno, t.quantidadesAulasBimestral, "
                   + "COALESCE(p.nomeProfessor, '') AS nomeProfessor "
                   + "FROM turma t "
                   + "LEFT JOIN responsavel r ON r.idTurma = t.idTurma "
                   + "LEFT JOIN professor p ON p.idUsuario = r.idUsuario "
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

    public List<Turma> listagemPorProfessor(int idUsuario) throws PersistenciaException {
        List<Turma> lista = new ArrayList<>();
        String sql = "SELECT t.idTurma, t.nomeTurma, t.anoLetivo, t.bimestre, "
                   + "t.nivelEscolar, t.turno, t.quantidadesAulasBimestral, "
                   + "COALESCE(p.nomeProfessor, '') AS nomeProfessor "
                   + "FROM turma t "
                   + "INNER JOIN responsavel r ON r.idTurma = t.idTurma "
                   + "LEFT JOIN professor p ON p.idUsuario = r.idUsuario "
                   + "WHERE r.idUsuario = ? "
                   + "ORDER BY t.nomeTurma";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, idUsuario);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        lista.add(montarTurma(rs));
                    }
                }
            }
            return lista;
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao listar turmas do professor: " + e.getMessage());
        }
    }

    public List<String> listarNomesProfessores() throws PersistenciaException {
        List<String> professores = new ArrayList<>();
        String sql = "SELECT nomeProfessor FROM professor ORDER BY nomeProfessor";

        try {
            Connection conn = ConexaoBD.getConexao();
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    professores.add(rs.getString("nomeProfessor"));
                }
            }
            return professores;
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao listar professores do banco: " + e.getMessage());
        }
    }

    private void vincularProfessor(Connection conn, int idTurma, String nomeProfessor) throws Exception {
        String sqlDel = "DELETE FROM responsavel WHERE idTurma = ?";
        try (PreparedStatement stmtDel = conn.prepareStatement(sqlDel)) {
            stmtDel.setInt(1, idTurma);
            stmtDel.executeUpdate();
        }

        if (nomeProfessor == null || nomeProfessor.isBlank() || "Selecione".equalsIgnoreCase(nomeProfessor.trim())) {
            throw new PersistenciaException("Selecione um professor responsável válido.");
        }

        String sqlBusca = "SELECT idUsuario FROM professor WHERE LOWER(TRIM(nomeProfessor)) = LOWER(TRIM(?)) LIMIT 1";
        Integer idUsuario = null;
        try (PreparedStatement stmtBusca = conn.prepareStatement(sqlBusca)) {
            stmtBusca.setString(1, nomeProfessor);
            try (ResultSet rs = stmtBusca.executeQuery()) {
                if (rs.next()) {
                    idUsuario = rs.getInt("idUsuario");
                }
            }
        }

        if (idUsuario == null) {
            throw new PersistenciaException("O professor '" + nomeProfessor + "' não foi encontrado no banco de dados.");
        }

        String sqlIns = "INSERT INTO responsavel (idTurma, idUsuario) VALUES (?, ?)";
        try (PreparedStatement stmtIns = conn.prepareStatement(sqlIns)) {
            stmtIns.setInt(1, idTurma);
            stmtIns.setInt(2, idUsuario);
            stmtIns.executeUpdate();
        }
    }

    private void rollbackSilencioso(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void restaurarAutoCommit(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }

    private Turma montarTurma(ResultSet rs) throws SQLException {
        return new Turma(
            rs.getString("nomeTurma"),
            String.valueOf(rs.getInt("anoLetivo")),
            rs.getString("bimestre"),
            rs.getString("nivelEscolar"),
            rs.getString("turno"),
            rs.getString("nomeProfessor"),
            rs.getInt("quantidadesAulasBimestral"),
            rs.getInt("idTurma")
        );
    }
}