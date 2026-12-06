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
        String sqlNextId = "SELECT COALESCE(MAX(idTurma), 0) + 1 FROM turma";
        String sql = "INSERT INTO turma (idTurma, nomeTurma, anoLetivo, bimestre, "
                   + "nivelEscolar, turno, quantidadesAulasBimestral) "
                   + "VALUES (?, ?, ?, ?, ?::nivelEnum, ?::turnoEnum, ?)";

        try {
            Connection conn = ConexaoBD.getConexao();
            int idGerado = turma.getId();
            if (idGerado <= 0) {
                try (PreparedStatement st = conn.prepareStatement(sqlNextId);
                     ResultSet rs = st.executeQuery()) {
                    if (rs.next()) idGerado = rs.getInt(1);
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
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao incluir turma no banco: " + e.getMessage());
        }
    }

    @Override
    public Turma consultar(int id) throws PersistenciaException {
        String sql = "SELECT idTurma, nomeTurma, anoLetivo, bimestre, "
                   + "nivelEscolar, turno, quantidadesAulasBimestral FROM turma WHERE idTurma = ?";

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

        try {
            Connection conn = ConexaoBD.getConexao();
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
        } catch (Exception e) {
            throw new PersistenciaException("Erro ao alterar turma no banco: " + e.getMessage());
        }
    }

    @Override
    public void excluir(int id) throws PersistenciaException {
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
        List<Turma> lista = new ArrayList<>();
        String sql = "SELECT idTurma, nomeTurma, anoLetivo, bimestre, "
                   + "nivelEscolar, turno, quantidadesAulasBimestral FROM turma ORDER BY nomeTurma";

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

    private Turma montarTurma(ResultSet rs) throws Exception {
        return new Turma(
            rs.getString("nomeTurma"),
            String.valueOf(rs.getInt("anoLetivo")),
            rs.getString("bimestre"),
            rs.getString("nivelEscolar"),
            rs.getString("turno"),
            "",
            rs.getInt("quantidadesAulasBimestral"),
            rs.getInt("idTurma")
        );
    }
}