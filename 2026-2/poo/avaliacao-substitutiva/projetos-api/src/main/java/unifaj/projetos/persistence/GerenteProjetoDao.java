package unifaj.projetos.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import unifaj.projetos.exception.RecursoNaoEncontradoException;
import unifaj.projetos.exception.RegraDeNegocioException;
import unifaj.projetos.model.GerenteProjeto;

/** DAO JDBC auxiliar para alimentar os formulários com os gerentes de projeto. */
@Repository
public class GerenteProjetoDao {

	private final JdbcTemplate jdbcTemplate;

	public GerenteProjetoDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public List<GerenteProjeto> listar() {
		String sql = "SELECT ID, NOME, EMAIL, PORTFOLIO FROM GerenteProjeto ORDER BY ID";
		try (Connection con = conexao();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			List<GerenteProjeto> lista = new ArrayList<>();
			while (rs.next()) {
				lista.add(mapear(rs));
			}
			return lista;
		} catch (SQLException e) {
			throw new RegraDeNegocioException("Erro de banco de dados: " + e.getMessage());
		}
	}

	public GerenteProjeto obter(int id) {
		String sql = "SELECT ID, NOME, EMAIL, PORTFOLIO FROM GerenteProjeto WHERE ID = ?";
		try (Connection con = conexao();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapear(rs);
				}
			}
		} catch (SQLException e) {
			throw new RegraDeNegocioException("Erro de banco de dados: " + e.getMessage());
		}
		throw new RecursoNaoEncontradoException("Gerente de projeto com id " + id + " não encontrado.");
	}

	public GerenteProjeto incluir(GerenteProjeto gp) {
		validar(gp);
		String sql = "INSERT INTO GerenteProjeto (NOME, EMAIL, PORTFOLIO) VALUES (?, ?, ?)";
		try (Connection con = conexao();
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, gp.getNome().trim());
			ps.setString(2, gp.getEmail());
			ps.setString(3, gp.getPortfolio());
			ps.executeUpdate();
			try (ResultSet chaves = ps.getGeneratedKeys()) {
				if (chaves.next()) {
					gp.setId(chaves.getInt(1));
				}
			}
		} catch (SQLException e) {
			throw traduzir(e);
		}
		return obter(gp.getId());
	}

	public GerenteProjeto atualizar(int id, GerenteProjeto gp) {
		validar(gp);
		String sql = "UPDATE GerenteProjeto SET NOME = ?, EMAIL = ?, PORTFOLIO = ? WHERE ID = ?";
		try (Connection con = conexao();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, gp.getNome().trim());
			ps.setString(2, gp.getEmail());
			ps.setString(3, gp.getPortfolio());
			ps.setInt(4, id);
			if (ps.executeUpdate() == 0) {
				throw new RecursoNaoEncontradoException("Gerente de projeto com id " + id + " não encontrado.");
			}
		} catch (SQLException e) {
			throw traduzir(e);
		}
		return obter(id);
	}

	public void excluir(int id) {
		String sql = "DELETE FROM GerenteProjeto WHERE ID = ?";
		try (Connection con = conexao();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			if (ps.executeUpdate() == 0) {
				throw new RecursoNaoEncontradoException("Gerente de projeto com id " + id + " não encontrado.");
			}
		} catch (SQLException e) {
			throw traduzir(e);
		}
	}

	private void validar(GerenteProjeto gp) {
		if (gp == null) {
			throw new RegraDeNegocioException("Gerente de projeto não informado.");
		}
		if (gp.getNome() == null || gp.getNome().isBlank()) {
			throw new RegraDeNegocioException("Nome do gerente de projeto é obrigatório.");
		}
	}

	private GerenteProjeto mapear(ResultSet rs) throws SQLException {
		return new GerenteProjeto(
				rs.getInt("ID"),
				rs.getString("NOME"),
				rs.getString("EMAIL"),
				rs.getString("PORTFOLIO"));
	}

	private Connection conexao() throws SQLException {
		return jdbcTemplate.getDataSource().getConnection();
	}

	private RegraDeNegocioException traduzir(SQLException e) {
		if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
			return new RegraDeNegocioException(
					"Gerente de projeto vinculado a projetos e não pode ser excluído. Detalhe: " + e.getMessage());
		}
		return new RegraDeNegocioException("Erro de banco de dados: " + e.getMessage());
	}
}
