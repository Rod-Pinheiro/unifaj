# projetos-api

API REST para gerenciamento de projetos: cadastro, controle de estado (não iniciado,
ativo, cancelado ou finalizado) e vínculo de cada projeto com seu gerente de projeto,
seu gerente funcional e o setor responsável.

Backend em Spring Boot com JDBC puro sobre H2, sem JPA. Interface web em HTML, CSS e
JavaScript consumindo a própria API via `fetch`.

## Tecnologias

- Java 17
- Spring Boot 4.2.0 (Web MVC e JDBC)
- H2 (banco em memória)
- Maven (com wrapper incluído)
- HTML, CSS e JavaScript

## Como executar

```bash
cd projetos-api
./mvnw spring-boot:run
```

- Interface web: <http://localhost:8080/>
- Console do H2: <http://localhost:8080/h2-console>
  - JDBC URL: `jdbc:h2:mem:projetosdb`
  - Usuário: `sa` · Senha: (vazia)

Na inicialização, `schema.sql` cria as tabelas e `data.sql` carrega dados de exemplo
(quatro projetos, dois gerentes de projeto, dois gerentes funcionais e três setores).

## Endpoints

### Projetos

| Método | Rota | Descrição |
|--------|------|-----------|
| `GET` | `/projeto` | lista todos os projetos |
| `GET` | `/projeto/{id}` | busca um projeto por id |
| `POST` | `/projeto` | cadastra um projeto |
| `PUT` | `/projeto/{id}` | atualiza todos os dados do projeto |
| `PATCH` | `/projeto/{id}/estado` | atualiza somente o estado |
| `DELETE` | `/projeto/{id}` | exclui o projeto |

### Gerentes funcionais

| Método | Rota | Descrição |
|--------|------|-----------|
| `GET` | `/gerente-funcional` | lista todos |
| `GET` | `/gerente-funcional/{id}` | busca por id |
| `POST` | `/gerente-funcional` | cadastra |
| `PUT` | `/gerente-funcional/{id}` | atualiza |
| `DELETE` | `/gerente-funcional/{id}` | exclui |

### Gerentes de projeto

`GET /gerente-projeto`, `GET /gerente-projeto/{id}` e `POST /gerente-projeto` — usado
para popular os formulários da interface.

Respostas de erro vêm em JSON com `timestamp`, `status`, `erro` e `mensagem`: `400` para
dados inválidos ou violação de integridade e `404` para registro inexistente.

### Exemplo

```bash
curl -X POST http://localhost:8080/projeto \
  -H 'Content-Type: application/json' \
  -d '{
    "nome": "Sistema de RH",
    "gp": { "id": 1 },
    "gf": { "id": 2 },
    "dataInicio": "2026-07-01",
    "estado": "NAO_INICIADO"
  }'
```

## Interface web

| Página | Função |
|--------|--------|
| `/projetos.html` | lista os projetos e permite finalizar |
| `/cadastro.html` | cadastra um projeto como não iniciado |
| `/finalizar.html` | finaliza um projeto pelo estado |

O JavaScript compartilhado fica em `src/main/resources/static/js/api.js`.

## Banco de dados

| Tabela | Conteúdo |
|--------|----------|
| `Projeto` | id, nome, gp, gf, data de início e estado |
| `GerenteProjeto` | id, nome, e-mail e portfólio |
| `GerenteFuncional` | id, nome, e-mail, cargo e setor |
| `Setor` | id, nome e descrição |

O acesso é feito com `JdbcTemplate` e `PreparedStatement` em `persistencia/`. Para trocar
o H2 por MySQL basta ajustar a URL, o driver e o dialeto em `application.properties`.

## Arquivo CSV

A classe `ProjetoArquivoService` lê e regrava `Projetos.csv` (listar, incluir, atualizar e
alterar estado). Para ver o funcionamento:

```bash
cd projetos-api
cp ../Projetos.csv ./Projetos.csv
./mvnw -q compile exec:java -Dexec.args="./Projetos.csv"
rm Projetos.csv
```

## Testes

```bash
cd projetos-api
./mvnw test
```

São 14 testes: serviço de CSV, DAO de projeto, controller REST e carregamento do contexto.

## Estrutura

```
projetos-api/
├── pom.xml
├── mvnw / mvnw.cmd / .mvn/
└── src/
    ├── main/java/unifaj/projetos/
    │   ├── modelo/         entidades de negócio
    │   ├── persistencia/   DAOs JDBC
    │   ├── controle/       controllers REST
    │   ├── arquivo/        leitura e gravação do CSV
    │   └── excecao/        exceções de negócio
    ├── main/resources/
    │   ├── schema.sql      criação das tabelas
    │   ├── data.sql        dados de exemplo
    │   └── static/         páginas, estilos e scripts
    └── test/java/unifaj/projetos/
```

Os diagramas de classes e do padrão Observer estão em `diagramas/`, com fontes
PlantUML e imagens renderizadas.
