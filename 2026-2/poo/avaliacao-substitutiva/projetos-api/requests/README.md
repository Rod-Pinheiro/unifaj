# Requisições prontas da API

Pasta com as chamadas REST da API para disparar em um cliente HTTP, em dois formatos:

- `projetos-api.postman_collection.json` — coleção no formato Postman v2.1: importe em
  **Postman → Import**, ou em Insomnia, Bruno e Thunder Client.
- `bruno/` — a mesma coleção em arquivos `.bru` do [Bruno](https://www.usebruno.com),
  texto puro versionável no Git.

## Como usar

1. Suba a aplicação (na pasta `projetos-api/`):

   ```bash
   ./mvnw spring-boot:run
   ```

2. Importe a coleção no seu cliente:
   - **Postman**: `Import` → `File` → `projetos-api.postman_collection.json`.
   - **Bruno**: `Open Collection` e escolha a pasta `bruno/`.

3. Configure as variáveis (as coleções já vêm com os valores padrão):

   | Variável | Valor padrão | Uso |
   |---|---|---|
   | `baseUrl` | `http://localhost:8080` | endereço da API |
   | `projetoId` | `1` | id nas chamadas de projeto |
   | `gerenteFuncionalId` | `1` | id nas chamadas de gerente funcional |
   | `gerenteProjetoId` | `1` | id nas chamadas de gerente de projeto |

4. Abra a requisição e clique em **Send** (ou `Ctrl+Enter`). Cada requisição tem um teste
   de status esperado, então o resultado aparece verde quando a API responde como esperado.

Os valores padrão apontam para os registros criados por `data.sql` na subida da aplicação.
As requisições **Incluir** guardam o id do registro criado nessas variáveis, então as
requisições seguintes (atualizar, alterar estado, excluir) passam a apontar para o registro
novo.

Para rodar tudo de uma vez, execute a coleção na ordem das pastas (Projeto, Gerente
funcional, Gerente de projeto): assim cada **Excluir** apaga o registro que o **Incluir**
acabou de criar e a sequência fecha 201 → 200 → 204 sem depender dos ids de exemplo.

Também dá para rodar sem abrir o Bruno, pelo CLI oficial:

```bash
cd bruno
npx @usebruno/cli run . -r --env Local
```

## Requisições

### Projeto

| Requisição | Método | Rota | Status esperado |
|---|---|---|---|
| Listar projetos | `GET` | `/projeto` | 200 |
| Obter projeto | `GET` | `/projeto/{{projetoId}}` | 200 |
| Incluir projeto | `POST` | `/projeto` | 201 |
| Atualizar projeto | `PUT` | `/projeto/{{projetoId}}` | 200 |
| Alterar estado do projeto | `PATCH` | `/projeto/{{projetoId}}/estado` | 200 |
| Excluir projeto | `DELETE` | `/projeto/{{projetoId}}` | 204 |
| Erro de validação | `POST` | `/projeto` | 400 |
| Projeto inexistente | `GET` | `/projeto/999` | 404 |

### Gerente funcional

| Requisição | Método | Rota | Status esperado |
|---|---|---|---|
| Listar gerentes funcionais | `GET` | `/gerente-funcional` | 200 |
| Obter gerente funcional | `GET` | `/gerente-funcional/{{gerenteFuncionalId}}` | 200 |
| Incluir gerente funcional | `POST` | `/gerente-funcional` | 201 |
| Atualizar gerente funcional | `PUT` | `/gerente-funcional/{{gerenteFuncionalId}}` | 200 |
| Excluir gerente funcional | `DELETE` | `/gerente-funcional/{{gerenteFuncionalId}}` | 204 |

### Gerente de projeto

| Requisição | Método | Rota | Status esperado |
|---|---|---|---|
| Listar gerentes de projeto | `GET` | `/gerente-projeto` | 200 |
| Obter gerente de projeto | `GET` | `/gerente-projeto/{{gerenteProjetoId}}` | 200 |
| Incluir gerente de projeto | `POST` | `/gerente-projeto` | 201 |
| Atualizar gerente de projeto | `PUT` | `/gerente-projeto/{{gerenteProjetoId}}` | 200 |
| Excluir gerente de projeto | `DELETE` | `/gerente-projeto/{{gerenteProjetoId}}` | 204 |

## Observações

- Os corpos de exemplo seguem o formato aceito pela API: `gp` e `gf` referenciam gerentes
  por `id`, `dataInicio` usa `AAAA-MM-DD` e `estado` aceita `NAO_INICIADO`, `ATIVO`,
  `CANCELADO` ou `FINALIZADO`.
- Os gerentes de exemplo (funcional e de projeto) têm projetos vinculados, então excluir
  um deles responde 400 por causa da chave estrangeira. Na execução completa da coleção isso
  não acontece: o **Incluir** guarda o id do registro novo e o **Excluir** apaga esse registro.
  Se você enviar o **Excluir** isolado, antes do **Incluir**, a resposta é 400.
- **Excluir projeto** apaga o registro de verdade; suba a aplicação de novo para restaurar
  os dados de exemplo, já que o H2 é em memória.
- Respostas de erro vêm em JSON com `timestamp`, `status`, `erro` e `mensagem`.
