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
   | `projetoId` | `1` | projeto de exemplo (listar, obter, atualizar, alterar estado) |
   | `gerenteFuncionalId` | `1` | gerente funcional de exemplo |
   | `gerenteProjetoId` | `1` | gerente de projeto de exemplo |
   | `projetoNovoId` | — | definida pelo **Incluir projeto**, usada pelo **Excluir projeto** |
   | `gerenteFuncionalNovoId` | — | definida pelo **Incluir gerente funcional** |
   | `gerenteProjetoNovoId` | — | definida pelo **Incluir gerente de projeto** |

4. Abra a requisição e clique em **Send** (ou `Ctrl+Enter`). Cada requisição tem um teste
   de status esperado, então o resultado aparece verde quando a API responde como esperado.

Os três primeiros ids apontam para os registros criados por `data.sql` na subida da
aplicação e **nunca são alterados** — por isso listar, obter, atualizar e alterar estado
funcionam em qualquer execução, mesmo depois de reiniciar o servidor.

As requisições **Incluir** criam um registro novo e guardam o id devolvido em
`projetoNovoId` (ou `gerenteFuncionalNovoId`, `gerenteProjetoNovoId`). O **Excluir** usa
esse id, então apaga o registro recém-criado e não os de exemplo.

Para rodar tudo de uma vez, execute a coleção na ordem das pastas (Projeto, Gerente
funcional, Gerente de projeto): o **Incluir** roda antes do **Excluir** e a sequência fecha
201 → 200 → 204. Se você mandar só o **Excluir**, sem o **Incluir** ter rodado, a variável
`...NovoId` está vazia e a requisição falha.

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
| Excluir projeto | `DELETE` | `/projeto/{{projetoNovoId}}` | 204 |
| Erro de validação | `POST` | `/projeto` | 400 |
| Projeto inexistente | `GET` | `/projeto/999` | 404 |

### Gerente funcional

| Requisição | Método | Rota | Status esperado |
|---|---|---|---|
| Listar gerentes funcionais | `GET` | `/gerente-funcional` | 200 |
| Obter gerente funcional | `GET` | `/gerente-funcional/{{gerenteFuncionalId}}` | 200 |
| Incluir gerente funcional | `POST` | `/gerente-funcional` | 201 |
| Atualizar gerente funcional | `PUT` | `/gerente-funcional/{{gerenteFuncionalId}}` | 200 |
| Excluir gerente funcional | `DELETE` | `/gerente-funcional/{{gerenteFuncionalNovoId}}` | 204 |

### Gerente de projeto

| Requisição | Método | Rota | Status esperado |
|---|---|---|---|
| Listar gerentes de projeto | `GET` | `/gerente-projeto` | 200 |
| Obter gerente de projeto | `GET` | `/gerente-projeto/{{gerenteProjetoId}}` | 200 |
| Incluir gerente de projeto | `POST` | `/gerente-projeto` | 201 |
| Atualizar gerente de projeto | `PUT` | `/gerente-projeto/{{gerenteProjetoId}}` | 200 |
| Excluir gerente de projeto | `DELETE` | `/gerente-projeto/{{gerenteProjetoNovoId}}` | 204 |

## Observações

- Os corpos de exemplo seguem o formato aceito pela API: `gp` e `gf` referenciam gerentes
  por `id`, `dataInicio` usa `AAAA-MM-DD` e `estado` aceita `NAO_INICIADO`, `ATIVO`,
  `CANCELADO` ou `FINALIZADO`.
- Os gerentes de exemplo (funcional e de projeto) têm projetos vinculados, então excluir
  um deles responde 400 por causa da chave estrangeira. Por isso o **Excluir** aponta para o
  registro criado pelo **Incluir**, e não para os de exemplo.
- **Excluir projeto** apaga o registro de verdade; suba a aplicação de novo para restaurar
  os dados de exemplo, já que o H2 é em memória.
- Respostas de erro vêm em JSON com `timestamp`, `status`, `erro` e `mensagem`.
