# Avaliação Substitutiva — Projeto Prático Integrado
## OO e Desenvolvimento de Aplicativos — 2026

Implementação completa das Questões 1 a 6: modelagem UML, manipulação de arquivo CSV,
DAO com JDBC (Spring Boot + H2, sem JPA), interface REST, interface HTML com `fetch`
e modelagem do padrão Observer.

O projeto `projetos-api` foi gerado pelo **Spring Initializr** (https://start.spring.io)
com Maven, Java 17, Spring Boot 4.2.0, group `unifaj`, artifact `projetos-api`,
package `unifaj.projetos` e dependências **Spring Web (WebMVC)**, **JDBC API** e **H2 Database**.
O Maven Wrapper (`./mvnw`) veio junto com o projeto gerado.

**Aluno(a):** ______________________  **RA:** ______________
**NOTA DA PROVA:** ______  **TRAB./ATIV.:** ______  **NOTA FINAL:** ______

---

## Estrutura entregue

```
avaliacao-substitutiva/
├── README.md                         este relatório
├── ROTEIRO-APRESENTACAO.md           roteiro de apresentação (Q1 → Q6)
├── Projetos.csv                      arquivo da Questão 2
├── diagramas/
│   ├── questao-1-classes.puml        fonte PlantUML da Questão 1
│   ├── questao-1-classes.png         diagrama renderizado (também em .svg)
│   ├── questao-6-observer.puml       fonte PlantUML da Questão 6
│   └── questao-6-observer.png        diagrama renderizado (também em .svg)
├── evidencias/
│   ├── demonstracao-curl.sh          script da demonstração REST (Questão 4)
│   ├── questao-2-arquivo.txt         saída da execução do CSV (Questão 2)
│   ├── questao-4-rest.txt            saída completa do curl (Questão 4)
│   ├── testes.txt                    saída do `./mvnw clean test` (14 testes)
│   ├── questao-5-*.png               telas da interface HTML (Questão 5)
│   └── questao-5-interacao.txt       prova da inclusão/finalização via HTML
└── projetos-api/                     aplicação Spring Boot (Questões 3, 4 e 5)
    ├── pom.xml
    ├── mvnw / mvnw.cmd / .mvn/        Maven Wrapper gerado pelo Initializr
    └── src/main/java/unifaj/projetos/
        ├── modelo/                   classes de negócio
        ├── persistencia/             DAOs JDBC
        ├── controle/                 controllers REST
        ├── arquivo/                  serviço CSV (Questão 2)
        └── excecao/
```

### Projeto base gerado no Spring Initializr

O esqueleto foi baixado diretamente do Initializr com o comando:

```bash
curl -sS https://start.spring.io/starter.zip \
  -d type=maven-project -d language=java -d bootVersion=4.2.0 \
  -d groupId=unifaj -d artifactId=projetos-api -d name=projetos-api \
  -d packageName=unifaj.projetos -d packaging=jar -d javaVersion=17 \
  -d dependencies=web,jdbc,h2 -o projetos-api.zip
unzip projetos-api.zip
```

Depois, o código das Questões 2–5 foi migrado para a estrutura gerada
(`src/main/java/unifaj/projetos/...`, `src/main/resources/...` e `src/test/java/...`),
mantendo o `ProjetosApiApplication`, o `mvnw` e as dependências do Initializr.
Para a Questão 2 foi acrescentado apenas o `exec-maven-plugin` no `pom.xml`.

---

## Questão 1 — Modelagem UML (2 pontos)

![Diagrama de Classes — Questão 1](diagramas/questao-1-classes.png)

Fontes: [`diagramas/questao-1-classes.puml`](diagramas/questao-1-classes.puml) ·
[`questao-1-classes.svg`](diagramas/questao-1-classes.svg)

### a) Classes de negócio com atributos (mínimo 8)

O modelo possui **9 classes de negócio + a enumeração `EstadoProjeto`** (10 elementos no pacote de negócio, fora HTML, Controllers e DAOs):

| # | Classe | Principais atributos | Papel no domínio |
|---|--------|----------------------|------------------|
| 1 | `Pessoa` (abstrata) | id, nome, email | base da hierarquia de pessoas |
| 2 | `GerenteProjeto` | portfolio | gerente do projeto (GP) |
| 3 | `GerenteFuncional` | cargo | responsável funcional (GF) |
| 4 | `Colaborador` | matricula, horasDisponiveis | pessoas que trabalham nos projetos |
| 5 | `Setor` | id, nome, descricao | área funcional do GF/colaborador |
| 6 | `Projeto` | id, nome, dataInicio, estado | entidade central |
| 7 | `EstadoProjeto` («enumeration») | NAO_INICIADO, ATIVO, CANCELADO, FINALIZADO | estado do projeto |
| 8 | `Alocacao` | horasSemanais, dataAlocacao | liga colaborador ↔ projeto, registrando quantas pessoas/horas atuam |
| 9 | `Relatorio` (abstrata) | titulo, dataGeracao | base para relatórios |
| 10 | `RelatorioProjetos` | totalProjetos | relatório consolidado dos projetos |

### b) Controllers e DAOs para 2 entidades principais

| Entidade principal | Controller | DAO |
|--------------------|------------|-----|
| `Projeto` | `ProjetoController` (listar, obter, incluir, atualizar, atualizarEstado, excluir) | `ProjetoDao` (incluir, listar, obter, atualizar, atualizarEstado, excluir) |
| `GerenteFuncional` | `GerenteFuncionalController` (listar, obter, incluir, atualizar, excluir) | `GerenteFuncionalDao` (incluir, listar, obter, atualizar, excluir) |

### c) Associações com cardinalidade e herança

**Heranças (2):**
- `Pessoa` ← `GerenteProjeto`, `GerenteFuncional`, `Colaborador`
- `Relatorio` ← `RelatorioProjetos`

**Associações principais:**

| Associação | Cardinalidade | Leitura |
|------------|---------------|---------|
| `Projeto` — `GerenteProjeto` | `0..*` para `1` | cada projeto tem exatamente 1 GP; um GP pode responder por vários projetos |
| `Projeto` — `GerenteFuncional` | `0..*` para `1` | cada projeto tem exatamente 1 GF |
| `Projeto` — `Alocacao` | `1` para `0..*` | um projeto possui várias alocações |
| `Colaborador` — `Alocacao` | `1` para `0..*` | um colaborador pode estar em vários projetos |
| `Setor` — `GerenteFuncional` | `1` para `0..*` | um setor possui vários GFs |
| `Setor` — `Colaborador` | `1` para `0..*` | um setor lota vários colaboradores |
| `RelatorioProjetos` — `Projeto` | `1` para `1..*` | um relatório consolida um ou mais projetos |
| `Projeto` — `EstadoProjeto` | `1` para `1` | todo projeto tem um estado |

### d) Páginas HTML → Controllers → DAOs

```
projetos.html ─┐
cadastro.html ─┼─ «usa fetch» ──> ProjetoController ── «usa» ──> ProjetoDao ──> Projeto
finalizar.html ┘
```

As três páginas da interface (listar, cadastrar e finalizar) dependem de
`ProjetoController`, que por sua vez usa `ProjetoDao`. O segundo par
`GerenteFuncionalController → GerenteFuncionalDao` também está modelado e implementado.

---

## Questão 2 — Arquivos (1 ponto)

Arquivo: [`Projetos.csv`](Projetos.csv)

```csv
id,nome,gp,gf,dataInicio,estado
1,Portal do Cliente,Ana Souza,Carlos Lima,2026-02-01,ATIVO
2,App Mobile,Ana Souza,Marina Alves,2026-03-10,NAO_INICIADO
3,Migração ERP,Bruno Costa,Carlos Lima,2026-01-15,ATIVO
4,Data Warehouse,Bruno Costa,Marina Alves,2025-11-20,FINALIZADO
```

Implementação: [`ProjetoArquivoService`](projetos-api/src/main/java/unifaj/projetos/arquivo/ProjetoArquivoService.java)

- `lerTodos()` — lê o CSV (com suporte a campos entre aspas) e devolve `List<Projeto>`;
- `atualizarEstado(id, novoEstado)` — localiza o projeto, altera o estado (ATIVO/FINALIZADO/etc.)
  e regrava o arquivo inteiro;
- `atualizar(id, dados)` — altera todos os campos;
- `incluir(projeto)` — acrescenta com o próximo id e estado `NAO_INICIADO`.

Demonstração executável: [`Questao2Demo`](projetos-api/src/main/java/unifaj/projetos/arquivo/Questao2Demo.java)

```bash
cd projetos-api
cp ../Projetos.csv /tmp/Projetos.csv
./mvnw -q compile exec:java -Dexec.args="/tmp/Projetos.csv"
```

Saída comprovada em [`evidencias/questao-2-arquivo.txt`](evidencias/questao-2-arquivo.txt):

```
=== LISTA INICIAL (todos os projetos) (4 projeto(s)) ===
ID   NOME                   GP             GF               INICIO       ESTADO
1    Portal do Cliente      Ana Souza      Carlos Lima      2026-02-01   ATIVO
2    App Mobile             Ana Souza      Marina Alves     2026-03-10   NAO_INICIADO
...
Atualizando o projeto 2 para FINALIZADO...
Atualizando o projeto 3 para ATIVO...

=== LISTA APÓS A ATUALIZAÇÃO (4 projeto(s)) ===
...
2    App Mobile             Ana Souza      Marina Alves     2026-03-10   FINALIZADO
```

O arquivo final gravado fica com `2,App Mobile,...,FINALIZADO`, comprovando a atualização.
Os testes `ProjetoCsvServiceTest` cobrem leitura, atualização ATIVO↔FINALIZADO, inclusão e erro de id inexistente.

---

## Questão 3 — DAO com JDBC (2 pontos)

Projeto Spring Boot: [`projetos-api`](projetos-api) · banco **H2**, acesso **JDBC puro**
(`JdbcTemplate` + `Connection`/`PreparedStatement`), **sem JPA**.

### Tabelas ([`schema.sql`](projetos-api/src/main/resources/schema.sql))

- `Projeto (ID, NOME, GP_ID, GF_ID, DATA_INICIO, ESTADO)` com FKs para os gerentes;
- `GerenteProjeto (ID, NOME, EMAIL, PORTFOLIO)`;
- `GerenteFuncional (ID, NOME, EMAIL, CARGO, SETOR_ID)`;
- `Setor (ID, NOME, DESCRICAO)`.

Dados iniciais em [`data.sql`](projetos-api/src/main/resources/data.sql) (4 projetos, 2 GPs, 2 GFs, 3 setores).

### DAO de Projeto ([`ProjetoDao`](projetos-api/src/main/java/unifaj/projetos/persistencia/ProjetoDao.java))

| Método | SQL | Observação |
|--------|-----|------------|
| `incluir(Projeto)` | `INSERT INTO Projeto ...` | usa `RETURN_GENERATED_KEYS`; estado padrão `NAO_INICIADO` |
| `listar()` | `SELECT ... JOIN ...` | devolve GP, GF e setor completos |
| `obter(int)` | `SELECT ... WHERE p.ID = ?` | lança 404 se não existir |
| `atualizar(int, Projeto)` | `UPDATE Projeto SET ...` | valida e devolve o registro atualizado |
| `atualizarEstado(int, EstadoProjeto)` | `UPDATE Projeto SET ESTADO = ?` | usado na finalização |
| `excluir(int)` | `DELETE FROM Projeto WHERE ID = ?` | 404 se não existir |

Validações: nome obrigatório, GP e GF obrigatórios, data de início obrigatória. Erros de
integridade (FK) são traduzidos para mensagem de negócio.

O segundo DAO, [`GerenteFuncionalDao`](projetos-api/src/main/java/unifaj/projetos/persistencia/GerenteFuncionalDao.java),
implementa o mesmo CRUD para o segundo agregado principal.

---

## Questão 4 — Interface REST (2 pontos)

Controller: [`ProjetoController`](projetos-api/src/main/java/unifaj/projetos/controle/ProjetoController.java)

| Método | URL | Ação | Sucesso |
|--------|-----|------|---------|
| GET | `/projeto` | listar todos | 200 |
| GET | `/projeto/{id}` | obter por id | 200 / 404 |
| POST | `/projeto` | incluir | 201 / 400 |
| PUT | `/projeto/{id}` | alterar | 200 / 404 |
| PATCH | `/projeto/{id}/estado` | alterar somente o estado | 200 / 404 |
| DELETE | `/projeto/{id}` | excluir | 204 / 404 |

Também há `/gerente-funcional` (CRUD completo) e `/gerente-projeto` (lista usado pelo formulário).

### Demonstração com curl

Script completo: [`evidencias/demonstracao-curl.sh`](evidencias/demonstracao-curl.sh).
Saída integral: [`evidencias/questao-4-rest.txt`](evidencias/questao-4-rest.txt).

**1) Listar**
```bash
curl -s http://localhost:8080/projeto | jq .
```

**2) Incluir como não iniciado**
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
Resposta `HTTP 201`:
```json
{
  "id": 100,
  "nome": "Sistema de RH",
  "gp": { "id": 1, "nome": "Ana Souza", "portfolio": "Portfólio Digital" },
  "gf": { "id": 2, "nome": "Marina Alves", "cargo": "Gerente de Pessoas" },
  "dataInicio": "2026-07-01",
  "estado": "NAO_INICIADO"
}
```

**3) Alterar**
```bash
curl -X PUT http://localhost:8080/projeto/100 \
  -H 'Content-Type: application/json' \
  -d '{
    "nome": "Sistema de RH (v2)",
    "gp": { "id": 2 },
    "gf": { "id": 1 },
    "dataInicio": "2026-07-05",
    "estado": "ATIVO"
  }'
```

**4) Finalizar (usado também pela Questão 5)**
```bash
curl -X PATCH http://localhost:8080/projeto/100/estado \
  -H 'Content-Type: application/json' \
  -d '{ "estado": "FINALIZADO" }'
```

**5) Excluir e confirmar 404**
```bash
curl -i -X DELETE http://localhost:8080/projeto/100   # HTTP 204
curl -i http://localhost:8080/projeto/100             # HTTP 404
```

**6) Erro de validação (400)**
```bash
curl -i -X POST http://localhost:8080/projeto \
  -H 'Content-Type: application/json' \
  -d '{ "nome": "", "dataInicio": "2026-07-01" }'
```

O log comprova os status `201`, `200`, `204`, `404` e `400`, além do JSON retornado em cada operação.

---

## Questão 5 — REST + HTML com fetch (2 pontos)

Páginas em [`src/main/resources/static`](projetos-api/src/main/resources/static):

| Página | Função | Chamada REST |
|--------|--------|--------------|
| [`projetos.html`](projetos-api/src/main/resources/static/projetos.html) | lista todos os projetos e permite finalizar | `GET /projeto`, `PATCH /projeto/{id}/estado` |
| [`cadastro.html`](projetos-api/src/main/resources/static/cadastro.html) | inclui projeto, carregando GP/GF | `POST /projeto` com `estado: "NAO_INICIADO"` |
| [`finalizar.html`](projetos-api/src/main/resources/static/finalizar.html) | seleciona e finaliza um projeto | `PATCH /projeto/{id}/estado` |

O JavaScript compartilhado está em [`js/api.js`](projetos-api/src/main/resources/static/js/api.js).

### Telas comprovadas

| Listagem | Cadastro |
|----------|----------|
| ![Listagem](evidencias/questao-5-projetos.png) | ![Cadastro](evidencias/questao-5-cadastro-resultado.png) |

| Finalização pela lista | Finalização pela página dedicada |
|------------------------|----------------------------------|
| ![Finalizado](evidencias/questao-5-finalizado.png) | ![Finalizar](evidencias/questao-5-finalizar-resultado.png) |

A interação real no navegador (Chromium headless) está registrada em
[`evidencias/questao-5-interacao.txt`](evidencias/questao-5-interacao.txt):

```
CADASTRO: Projeto #101 — Integração CRM cadastrado com estado Não iniciado.
LINHA NOVA: 101 Integração CRM Ana Souza Marina Alves 01/08/2026 Não iniciado Finalizar
FINALIZAR (lista): Projeto #101 — Integração CRM marcado como Finalizado.
LINHA FINALIZADA: 101 Integração CRM Ana Souza Marina Alves 01/08/2026 Finalizado —
FINALIZAR (página): Projeto #1 — Portal do Cliente agora está Finalizado.
```

Isso comprova os três itens pedidos: listar, incluir como **não iniciado** e finalizar
alterando o estado.

> Observação: o enunciado da Questão 5 cita “classe Carro/CarroController”, mas os itens
> pedem explicitamente **Projetos**. A implementação seguiu o tema e os itens (Projeto),
> conforme as Questões 2–4.

---

## Questão 6 — Padrão Observer (1 ponto)

![Diagrama Observer — Questão 6](diagramas/questao-6-observer.png)

Fontes: [`diagramas/questao-6-observer.puml`](diagramas/questao-6-observer.puml) ·
[`questao-6-observer.svg`](diagramas/questao-6-observer.svg)

Participantes do padrão:

| Papel | Classe | Responsabilidade |
|-------|--------|------------------|
| Subject (abstrato) | `Subject` | mantém a lista de observadores e dispara `notificarObservadores()` |
| ConcreteSubject | `Projeto` | ao `alterarEstado(...)`, notifica os observadores |
| Observer | `Observador` «interface» | contrato `atualizar(projeto)` |
| ConcreteObserver | `GerenteFuncionalSession` | recebe a alteração e atualiza o `GerenteFuncional` |
| Repositório/registro | `ProjetoDao` | salva o projeto e registra o observer na sessão |
| Destinatário | `GerenteFuncional` | recebe a notificação (`receberNotificacao`) |

Fluxo modelado: `ProjetoDao.salvar(projeto)` → `ProjetoDao.registrarObservador(projeto, sessão)`
→ alteração de estado em `Projeto` → `notificarObservadores()` → `GerenteFuncionalSession.atualizar(projeto)`
→ `GerenteFuncional.receberNotificacao(...)`.

Conforme o enunciado, esta questão é **somente modelagem** (não há implementação do Observer).

---

## Como executar e testar

Pré-requisitos: Java 17+ e Maven.

```bash
cd projetos-api

# testes automatizados (14 testes)
./mvnw test

# executar a aplicação
./mvnw spring-boot:run
# interface: http://localhost:8080/
# H2 console: http://localhost:8080/h2-console
#   JDBC URL: jdbc:h2:mem:projetosdb | usuário: sa | senha: (vazia)

# demonstração REST (com a aplicação no ar)
../evidencias/demonstracao-curl.sh
```

Resultado dos testes (evidência completa em
[`evidencias/testes.txt`](evidencias/testes.txt)):

```
[INFO] Running unifaj.projetos.arquivo.ProjetoCsvServiceTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running unifaj.projetos.controle.ProjetoRestControllerTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running unifaj.projetos.persistencia.ProjetoDaoTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running unifaj.projetos.ProjetosApiApplicationTests
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] Tests run: 14, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

## Checklist do enunciado

- [x] **1a** 9 classes de negócio + enumeração (10 elementos, mínimo 8 classes)
- [x] **1b** Controllers e DAOs para `Projeto` e `GerenteFuncional`
- [x] **1c** Associações com cardinalidade + 2 heranças
- [x] **1d** Páginas HTML associadas aos Controllers, que usam os DAOs
- [x] **2** Leitura do CSV e atualização de estado (ATIVO/FINALIZADO)
- [x] **3** DAO JDBC com incluir, alterar, listar e excluir — Spring Boot + H2, sem JPA
- [x] **4** REST CRUD de Projeto demonstrado com curl (URLs, JSON e status)
- [x] **5** HTML com fetch: listar, incluir como não iniciado e finalizar
- [x] **6** Diagrama UML do padrão Observer (somente modelagem)
