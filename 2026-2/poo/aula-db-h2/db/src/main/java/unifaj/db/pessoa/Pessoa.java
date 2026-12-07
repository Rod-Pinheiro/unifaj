package unifaj.db.pessoa;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pessoa {
	private int id;
	private String nome;
	private String endereco;
	private String telefone;
}
