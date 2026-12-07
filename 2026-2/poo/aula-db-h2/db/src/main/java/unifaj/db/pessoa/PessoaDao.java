package unifaj.db.pessoa;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@Repository
public class PessoaDao {


	@Autowired
  JdbcTemplate jdbcTemplate;

	private void validarPessoa(Pessoa p, boolean isInsert) throws Exception {
		if (p.getNome() == null || p.getNome().trim().isEmpty()) {
			throw new Exception("Nome é obrigatório.");
		}
		if (p.getEndereco() == null || p.getEndereco().trim().isEmpty()) {
			throw new Exception("Endereço é obrigatório.");
		}
		if (p.getTelefone() == null || p.getTelefone().trim().isEmpty()) {
			throw new Exception("Telefone é obrigatório.");
		}
	}

	public Pessoa incluir(Pessoa p) throws Exception {
		validarPessoa(p, true);
		String sqlInsert = "INSERT INTO Pessoa (NOME, ENDERECO, TELEFONE) "
				+ "VALUES (?, ?, ?)";
		try (Connection con = jdbcTemplate.getDataSource().getConnection();
				PreparedStatement ps = con.prepareStatement(
						sqlInsert, Statement.RETURN_GENERATED_KEYS);) {
			ps.setString(1, p.getNome());
			ps.setString(2, p.getEndereco());
			ps.setString(3, p.getTelefone());
			int result = ps.executeUpdate();
			if (result == 1) {
				ResultSet tableKeys = ps.getGeneratedKeys(); //ID Gerado.
				tableKeys.next();
				p.setId(tableKeys.getInt(1));
				System.out.println("Pessoa inserida com sucesso: " + p.getNome());
				return p;
			}
			throw new Exception("Erro ao inserir no banco.");
		}
	}

	public List<Pessoa> listar() throws Exception {
		String sqlSelect = "select ID, NOME, ENDERECO, TELEFONE from Pessoa";
		try (Connection con = jdbcTemplate.getDataSource().getConnection();
				PreparedStatement ps = con.prepareStatement(sqlSelect);) {
			List<Pessoa> lista = new ArrayList<>();
			try (ResultSet rs = ps.executeQuery();) {
				while (rs.next()) {
					Pessoa p = new Pessoa();
					p.setId(rs.getInt("id"));
					p.setNome(rs.getString("nome"));
					p.setEndereco(rs.getString("endereco"));
					p.setTelefone(rs.getString("telefone"));
					lista.add(p);
				}
			}
			return lista;
		}
	}

	public Pessoa obter(int id) throws Exception {
		String sqlSelect = "select ID, NOME, ENDERECO, TELEFONE from Pessoa where id = ?";
		try (Connection con = jdbcTemplate.getDataSource().getConnection();
				PreparedStatement ps = con.prepareStatement(sqlSelect);) {
			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery();) {
				if (rs.next()) {
					Pessoa p = new Pessoa();
					p.setId(rs.getInt("id"));
					p.setNome(rs.getString("nome"));
					p.setEndereco(rs.getString("endereco"));
					p.setTelefone(rs.getString("telefone"));
					return p;
				}
			}
			throw new Exception("Id não encontrado na tabela");
		}
	}

	public Pessoa atualizar(int id, Pessoa p) throws Exception {
		String sqlUpdate = "UPDATE Pessoa SET NOME = ?, ENDERECO = ?, TELEFONE = ? "
				+ "WHERE ID = ?";
		try (Connection con = jdbcTemplate.getDataSource().getConnection();
				PreparedStatement ps = con.prepareStatement(sqlUpdate);) {
			ps.setString(1, p.getNome());
			ps.setString(2, p.getEndereco());
			ps.setString(3, p.getTelefone());
			ps.setInt(4, id);
			int result = ps.executeUpdate();
			if (result == 1) {
				System.out.println("Pessoa atualizada com sucesso.");
				return p;
			}
			throw new Exception("Id não encontrado na tabela");
		}
	}

	public boolean excluir(int id) throws Exception {
		String sqlDelete = "DELETE FROM Pessoa WHERE ID = ?";
		try (Connection con = jdbcTemplate.getDataSource().getConnection();
				PreparedStatement ps = con.prepareStatement(sqlDelete);) {
			ps.setInt(1, id);
			int result = ps.executeUpdate();
			if (result == 1) {
				System.out.println("Pessoa excluída com sucesso.");
				return true;
			}
			throw new Exception("Id não encontrado na tabela");
		}
	}
}
