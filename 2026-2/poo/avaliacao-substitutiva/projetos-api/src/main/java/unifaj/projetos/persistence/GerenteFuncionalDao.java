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
import unifaj.projetos.model.GerenteFuncional;
import unifaj.projetos.model.Setor;

/** DAO JDBC do segundo agregado principal: GerenteFuncional. */
@Repository
public class GerenteFuncionalDao {

	private static final String SELECT_BASE = """
			SELECT gf.ID, gf.NOME, gf.EMAIL, gf.CARGO,
			       s.ID AS SETOR_ID, s.NOME AS SETOR_NOME, s.DESCRICAO AS SETOR_DESCRICAO
			FROM GerenteFuncional gf
			JOIN Setor s ON s.ID = gf.SETOR_ID
			""";

	private final JdbcTemplate jdbcTemplate;

	public GerenteFuncionalDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public GerenteFuncional incluir(GerenteFuncional gf) {
		validar(gf);
		String sql = "INSERT INTO GerenteFuncional (NOME, EMAIL, CARGO, SETOR_ID) VALUES (?, ?, ?, ?)";
		try (Connection con = conexao();
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, gf.getNome().trim());
			ps.setString(2, gf.getEmail());
			ps.setString(3, gf.getCargo());
			ps.setInt(4, gf.getSetor().getId());
			if (ps.executeUpdate() != 1) {
				throw new RegraDeNegocioException("Erro ao incluir o gerente funcional.");
			}
			try (ResultSet chaves = ps.getGeneratedKeys()) {
				if (chaves.next()) {
					gf.setId(chaves.getInt(1));
				}
			}
		} catch (SQLException e) {
			throw traduzir(e);
		}
		return obter(gf.getId());
	}

	public List<GerenteFuncional> listar() {
		String sql = SELECT_BASE + " ORDER BY gf.ID";
		try (Connection con = conexao();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			List<GerenteFuncional> lista = new ArrayList<>();
			while (rs.next()) {
				lista.add(mapear(rs));
			}
			return lista;
		} catch (SQLException e) {
			throw traduzir(e);
		}
	}

	public GerenteFuncional obter(int id) {
		String sql = SELECT_BASE + " WHERE gf.ID = ?";
		try (Connection con = conexao();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapear(rs);
				}
			}
		} catch (SQLException e) {
			throw traduzir(e);
		}
		throw new RecursoNaoEncontradoException("Gerente funcional com id " + id + " não encontrado.");
	}

	public GerenteFuncional atualizar(int id, GerenteFuncional gf) {
		validar(gf);
		String sql = "UPDATE GerenteFuncional SET NOME = ?, EMAIL = ?, CARGO = ?, SETOR_ID = ? WHERE ID = ?";
		try (Connection con = conexao();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, gf.getNome().trim());
			ps.setString(2, gf.getEmail());
			ps.setString(3, gf.getCargo());
			ps.setInt(4, gf.getSetor().getId());
			ps.setInt(5, id);
			if (ps.executeUpdate() == 0) {
				throw new RecursoNaoEncontradoException("Gerente funcional com id " + id + " não encontrado.");
			}
		} catch (SQLException e) {
			throw traduzir(e);
		}
		return obter(id);
	}

	public void excluir(int id) {
		String sql = "DELETE FROM GerenteFuncional WHERE ID = ?";
		try (Connection con = conexao();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			if (ps.executeUpdate() == 0) {
				throw new RecursoNaoEncontradoException("Gerente funcional com id " + id + " não encontrado.");
			}
		} catch (SQLException e) {
			throw traduzir(e);
		}
	}

	private void validar(GerenteFuncional gf) {
		if (gf == null) {
			throw new RegraDeNegocioException("Gerente funcional não informado.");
		}
		if (gf.getNome() == null || gf.getNome().isBlank()) {
			throw new RegraDeNegocioException("Nome do gerente funcional é obrigatório.");
		}
		if (gf.getSetor() == null || gf.getSetor().getId() == null || gf.getSetor().getId() <= 0) {
			throw new RegraDeNegocioException("Setor do gerente funcional é obrigatório.");
		}
	}

	private GerenteFuncional mapear(ResultSet rs) throws SQLException {
		Setor setor = new Setor(
				rs.getInt("SETOR_ID"),
				rs.getString("SETOR_NOME"),
				rs.getString("SETOR_DESCRICAO"));
		return new GerenteFuncional(
				rs.getInt("ID"),
				rs.getString("NOME"),
				rs.getString("EMAIL"),
				rs.getString("CARGO"),
				setor);
	}

	private Connection conexao() throws SQLException {
		return jdbcTemplate.getDataSource().getConnection();
	}

	private RegraDeNegocioException traduzir(SQLException e) {
		if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
			return new RegraDeNegocioException(
					"Setor inexistente ou gerente vinculado a projetos. Detalhe: " + e.getMessage());
		}
		return new RegraDeNegocioException("Erro de banco de dados: " + e.getMessage());
	}
}
