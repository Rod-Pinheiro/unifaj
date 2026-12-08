package unifaj.projetos.persistencia;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import unifaj.projetos.excecao.RecursoNaoEncontradoException;
import unifaj.projetos.excecao.RegraDeNegocioException;
import unifaj.projetos.modelo.EstadoProjeto;
import unifaj.projetos.modelo.GerenteFuncional;
import unifaj.projetos.modelo.GerenteProjeto;
import unifaj.projetos.modelo.Projeto;
import unifaj.projetos.modelo.Setor;

/**
 * DAO de Projeto utilizando JDBC puro (sem JPA), conforme a Questão 3.
 */
@Repository
public class ProjetoDao {

	private static final String SELECT_BASE = """
			SELECT p.ID, p.NOME, p.DATA_INICIO, p.ESTADO,
			       gp.ID AS GP_ID, gp.NOME AS GP_NOME, gp.EMAIL AS GP_EMAIL,
			       gp.PORTFOLIO AS GP_PORTFOLIO,
			       gf.ID AS GF_ID, gf.NOME AS GF_NOME, gf.EMAIL AS GF_EMAIL,
			       gf.CARGO AS GF_CARGO,
			       s.ID AS SETOR_ID, s.NOME AS SETOR_NOME, s.DESCRICAO AS SETOR_DESCRICAO
			FROM Projeto p
			JOIN GerenteProjeto gp ON gp.ID = p.GP_ID
			JOIN GerenteFuncional gf ON gf.ID = p.GF_ID
			LEFT JOIN Setor s ON s.ID = gf.SETOR_ID
			""";

	private final JdbcTemplate jdbcTemplate;

	public ProjetoDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public Projeto incluir(Projeto p) {
		validar(p);
		if (p.getEstado() == null) {
			p.setEstado(EstadoProjeto.NAO_INICIADO);
		}
		String sql = "INSERT INTO Projeto (NOME, GP_ID, GF_ID, DATA_INICIO, ESTADO) VALUES (?, ?, ?, ?, ?)";
		try (Connection con = conexao();
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, p.getNome().trim());
			ps.setInt(2, p.getGp().getId());
			ps.setInt(3, p.getGf().getId());
			ps.setDate(4, Date.valueOf(p.getDataInicio()));
			ps.setString(5, p.getEstado().name());
			int linhas = ps.executeUpdate();
			if (linhas != 1) {
				throw new RegraDeNegocioException("Erro ao incluir o projeto.");
			}
			try (ResultSet chaves = ps.getGeneratedKeys()) {
				if (chaves.next()) {
					p.setId(chaves.getInt(1));
				}
			}
		} catch (SQLException e) {
			throw traduzir(e);
		}
		return obter(p.getId());
	}

	public List<Projeto> listar() {
		String sql = SELECT_BASE + " ORDER BY p.ID";
		try (Connection con = conexao();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			List<Projeto> lista = new ArrayList<>();
			while (rs.next()) {
				lista.add(mapear(rs));
			}
			return lista;
		} catch (SQLException e) {
			throw traduzir(e);
		}
	}

	public Projeto obter(int id) {
		String sql = SELECT_BASE + " WHERE p.ID = ?";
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
		throw new RecursoNaoEncontradoException("Projeto com id " + id + " não encontrado.");
	}

	public Projeto atualizar(int id, Projeto p) {
		validar(p);
		if (p.getEstado() == null) {
			p.setEstado(EstadoProjeto.NAO_INICIADO);
		}
		String sql = "UPDATE Projeto SET NOME = ?, GP_ID = ?, GF_ID = ?, DATA_INICIO = ?, ESTADO = ? WHERE ID = ?";
		try (Connection con = conexao();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, p.getNome().trim());
			ps.setInt(2, p.getGp().getId());
			ps.setInt(3, p.getGf().getId());
			ps.setDate(4, Date.valueOf(p.getDataInicio()));
			ps.setString(5, p.getEstado().name());
			ps.setInt(6, id);
			int linhas = ps.executeUpdate();
			if (linhas == 0) {
				throw new RecursoNaoEncontradoException("Projeto com id " + id + " não encontrado.");
			}
		} catch (SQLException e) {
			throw traduzir(e);
		}
		return obter(id);
	}

	public Projeto atualizarEstado(int id, EstadoProjeto estado) {
		if (estado == null) {
			throw new RegraDeNegocioException("Estado do projeto é obrigatório.");
		}
		String sql = "UPDATE Projeto SET ESTADO = ? WHERE ID = ?";
		try (Connection con = conexao();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, estado.name());
			ps.setInt(2, id);
			int linhas = ps.executeUpdate();
			if (linhas == 0) {
				throw new RecursoNaoEncontradoException("Projeto com id " + id + " não encontrado.");
			}
		} catch (SQLException e) {
			throw traduzir(e);
		}
		return obter(id);
	}

	public void excluir(int id) {
		String sql = "DELETE FROM Projeto WHERE ID = ?";
		try (Connection con = conexao();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			int linhas = ps.executeUpdate();
			if (linhas == 0) {
				throw new RecursoNaoEncontradoException("Projeto com id " + id + " não encontrado.");
			}
		} catch (SQLException e) {
			throw traduzir(e);
		}
	}

	private void validar(Projeto p) {
		if (p == null) {
			throw new RegraDeNegocioException("Projeto não informado.");
		}
		if (p.getNome() == null || p.getNome().isBlank()) {
			throw new RegraDeNegocioException("Nome do projeto é obrigatório.");
		}
		if (p.getGp() == null || p.getGp().getId() == null || p.getGp().getId() <= 0) {
			throw new RegraDeNegocioException("Gerente de projeto (gp) é obrigatório.");
		}
		if (p.getGf() == null || p.getGf().getId() == null || p.getGf().getId() <= 0) {
			throw new RegraDeNegocioException("Gerente funcional (gf) é obrigatório.");
		}
		if (p.getDataInicio() == null) {
			throw new RegraDeNegocioException("Data de início é obrigatória.");
		}
	}

	private Projeto mapear(ResultSet rs) throws SQLException {
		GerenteProjeto gp = new GerenteProjeto(
				rs.getInt("GP_ID"),
				rs.getString("GP_NOME"),
				rs.getString("GP_EMAIL"),
				rs.getString("GP_PORTFOLIO"));

		Setor setor = null;
		int setorId = rs.getInt("SETOR_ID");
		if (!rs.wasNull()) {
			setor = new Setor(setorId, rs.getString("SETOR_NOME"), rs.getString("SETOR_DESCRICAO"));
		}

		GerenteFuncional gf = new GerenteFuncional(
				rs.getInt("GF_ID"),
				rs.getString("GF_NOME"),
				rs.getString("GF_EMAIL"),
				rs.getString("GF_CARGO"),
				setor);

		java.sql.Date data = rs.getDate("DATA_INICIO");
		return new Projeto(
				rs.getInt("ID"),
				rs.getString("NOME"),
				gp,
				gf,
				data == null ? null : data.toLocalDate(),
				EstadoProjeto.valueOf(rs.getString("ESTADO")));
	}

	private Connection conexao() throws SQLException {
		return jdbcTemplate.getDataSource().getConnection();
	}

	private RegraDeNegocioException traduzir(SQLException e) {
		if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
			return new RegraDeNegocioException(
					"Gerente ou setor inexistente, ou registro referenciado por outro. Detalhe: " + e.getMessage());
		}
		return new RegraDeNegocioException("Erro de banco de dados: " + e.getMessage());
	}
}
