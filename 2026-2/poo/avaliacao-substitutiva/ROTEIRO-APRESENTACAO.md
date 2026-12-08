# Roteiro de Apresentação
## Avaliação Substitutiva — OO e Desenvolvimento de Aplicativos

**Projeto:** `avaliacao-substitutiva` · **Aplicação:** `projetos-api`
**Stack:** Java 17 · Spring Boot 4.2.0 · Maven · H2 · JDBC · HTML/CSS/JavaScript (`fetch`)
**Duração sugerida:** 12–15 minutos (roteiro completo de 15 min; cortes indicados ao final)
**Ordem:** Questão 1 → Questão 2 → Questão 3 → Questão 4 → Questão 5 → Questão 6

---

## 1. Antes de começar — checklist de 2 minutos

Execute uma vez, antes de entrar na sala/apresentação:

```bash
cd /home/rod/Work/unifaj/2026-2/poo/avaliacao-substitutiva/projetos-api

# 1) Confirme que os testes passam (14 testes)
./mvnw -q test

# 2) Suba a aplicação
./mvnw spring-boot:run
```

Deixe abertos:

- [ ] Diagrama da Questão 1: `diagramas/questao-1-classes.png`
- [ ] Diagrama da Questão 6: `diagramas/questao-6-observer.png`
- [ ] Navegador em `http://localhost:8080/`
- [ ] Navegador no H2 Console: `http://localhost:8080/h2-console`
- [ ] Terminal na pasta `projetos-api`
- [ ] Evidências em `evidencias/` (plano B)

Deixe preparado no terminal:

```bash
# Para a demonstração da Questão 2 (não altera o CSV original)
cp ../Projetos.csv /tmp/Projetos.csv

# Para a demonstração da Questão 4
ls -l ../evidencias/demonstracao-curl.sh
```

> **Dica:** se a aplicação já estiver no ar, não rode `spring-boot:run` de novo.
> Se a porta 8080 estiver ocupada, veja o Plano B no final.

---

## 2. Cronograma da apresentação

| Momento | Tempo | Acumulado | O que mostrar |
|---------|-------|-----------|----------------|
| Abertura | 0:45 | 0:45 | Contexto e stack |
| **Q1 — UML** | 3:00 | 3:45 | Diagrama de classes |
| **Q2 — Arquivos** | 2:00 | 5:45 | CSV antes/depois |
| **Q3 — DAO JDBC** | 2:15 | 8:00 | Código, schema e testes |
| **Q4 — REST** | 2:30 | 10:30 | curl e JSONs |
| **Q5 — HTML/fetch** | 2:30 | 13:00 | Listar, incluir e finalizar |
| **Q6 — Observer** | 1:45 | 14:45 | Diagrama e fluxo |
| Encerramento | 0:30 | 15:15 | Checklist da nota |

**Se precisar de 10 minutos:** reduza Q2 para 1 min (mostre só a saída pronta),
Q3 para 1 min (mostre o DAO e o resultado dos testes) e faça apenas um `curl`
na Q4. Mantenha Q5 e Q6, que são as demonstrações mais visuais.

---

## 3. Abertura (0:00–0:45)

**Fala:**

> “Boa tarde. Vou apresentar a Avaliação Substitutiva de OO e Desenvolvimento de
> Aplicativos. O projeto se chama **projetos-api** e foi gerado no **Spring Initializr**
> com Java 17, Spring Boot 4.2.0, Maven, Spring Web, JDBC e banco H2.
>
> A aplicação está dividida em quatro partes: classes de negócio, DAOs com JDBC,
> controllers REST e páginas HTML com `fetch`. Vou seguir exatamente a ordem das
> questões 1 a 6.”

**Mostre rapidamente:**

```bash
find src/main/java/unifaj/projetos -maxdepth 2 -type d | sort
```

Resultado esperado:

```text
src/main/java/unifaj/projetos
src/main/java/unifaj/projetos/arquivo
src/main/java/unifaj/projetos/controle
src/main/java/unifaj/projetos/excecao
src/main/java/unifaj/projetos/modelo
src/main/java/unifaj/projetos/persistencia
```

---

## 4. Questão 1 — Modelagem UML (0:45–3:45)

**Abra:** `diagramas/questao-1-classes.png`

### 4.1 Fala de abertura da questão

> “A Questão 1 pede a modelagem UML do tema: uma organização com projetos,
> estado dos projetos, gerentes de projeto e gerentes funcionais, pessoas
> trabalhando nos projetos e geração de relatórios. O diagrama está separado
> em quatro pacotes: **Negócio**, **Controle**, **Persistência** e **Visão**.”

### 4.2 O que apontar no diagrama

1. **Pacote Negócio — 10 elementos (9 classes + enumeração)**
   - `Pessoa` (abstrata), `GerenteProjeto`, `GerenteFuncional`, `Colaborador`
   - `Setor`, `Projeto`, `EstadoProjeto` (enumeração)
   - `Alocacao`, `Relatorio` (abstrata), `RelatorioProjetos`

   **Fala:**
   > “O enunciado pede no mínimo 8 classes de negócio. Eu modelei 9 classes mais
   > a enumeração `EstadoProjeto`, totalizando 10 elementos no pacote de negócio,
   > sem contar HTML, controllers e DAOs. A classe `Projeto` concentra id, nome,
   > data de início e estado. O estado é uma enumeração com os quatro valores
   > pedidos: não iniciado, ativo, cancelado e finalizado.”

2. **Herança**
   - `Pessoa` ← `GerenteProjeto`, `GerenteFuncional`, `Colaborador`
   - `Relatorio` ← `RelatorioProjetos`

   **Fala:**
   > “Tenho duas heranças. A principal é `Pessoa`, que generaliza os três tipos de
   > pessoa da organização. A segunda é `Relatorio`, que generaliza o relatório
   > consolidado de projetos.”

3. **Associações e cardinalidades**
   - `Projeto 0..* — 1 GerenteProjeto` (cada projeto tem 1 GP; um GP pode ter vários projetos)
   - `Projeto 0..* — 1 GerenteFuncional` (cada projeto tem 1 GF)
   - `Projeto 1 — 0..* Alocacao` e `Colaborador 1 — 0..* Alocacao`
   - `Setor 1 — 0..* GerenteFuncional` e `Setor 1 — 0..* Colaborador`
   - `RelatorioProjetos 1 — 1..* Projeto`
   - `Projeto 1 — 1 EstadoProjeto`

   **Fala:**
   > “As alocações resolvem a parte de ‘quantas pessoas trabalham no projeto’:
   > cada alocação liga um colaborador a um projeto e registra as horas semanais.
   > Assim eu consigo saber quantas pessoas e quantas horas cada projeto tem.”

4. **Controllers e DAOs para 2 entidades principais**
   - `ProjetoController` → `ProjetoDao`
   - `GerenteFuncionalController` → `GerenteFuncionalDao`

   **Fala:**
   > “Para as duas entidades principais, Projeto e GerenteFuncional, modelei o
   > controller e o DAO com os métodos de listar, obter, incluir, alterar e excluir.”

5. **Páginas HTML como objetos**
   - `projetos.html`, `cadastro.html`, `finalizar.html`
   - Cada uma tem uma dependência `«usa fetch»` para `ProjetoController`
   - O controller depende do `ProjetoDao`

   **Fala:**
   > “O item d pede as páginas HTML associadas aos controllers, e estes aos DAOs.
   > As três páginas apontam para o `ProjetoController`, que por sua vez usa o
   > `ProjetoDao`.”

### 4.3 Transição para a Q2

> “Com o modelo pronto, a Questão 2 parte para a manipulação de arquivo, sem banco.”

---

## 5. Questão 2 — Arquivos/CSV (3:45–5:45)

**Mostre o arquivo:**

```bash
cat ../Projetos.csv
```

Conteúdo:

```csv
id,nome,gp,gf,dataInicio,estado
1,Portal do Cliente,Ana Souza,Carlos Lima,2026-02-01,ATIVO
2,App Mobile,Ana Souza,Marina Alves,2026-03-10,NAO_INICIADO
3,Migração ERP,Bruno Costa,Carlos Lima,2026-01-15,ATIVO
4,Data Warehouse,Bruno Costa,Marina Alves,2025-11-20,FINALIZADO
```

**Fala:**

> “A Questão 2 pede duas coisas: ler o arquivo e exibir todos os projetos;
> e atualizar um projeto, por exemplo, mudando de ativo para finalizado.
> Eu implementei o `ProjetoArquivoService`, que lê o CSV, converte cada linha
> em um objeto `Projeto` e regrava o arquivo após a alteração.”

**Rode a demonstração:**

```bash
cp ../Projetos.csv /tmp/Projetos.csv
./mvnw -q compile exec:java -Dexec.args="/tmp/Projetos.csv"
```

**Enquanto roda, narre:**

> “Primeiro ele exibe a lista inicial. Depois atualiza o projeto 2 para
> `FINALIZADO` e o projeto 3 para `ATIVO`. No final ele mostra o conteúdo
> do arquivo já gravado.”

**Resultado esperado (resumo):**

```text
=== LISTA INICIAL (todos os projetos) (4 projeto(s)) ===
1  Portal do Cliente  Ana Souza    Carlos Lima   2026-02-01  ATIVO
2  App Mobile         Ana Souza    Marina Alves  2026-03-10  NAO_INICIADO
3  Migração ERP       Bruno Costa  Carlos Lima   2026-01-15  ATIVO
4  Data Warehouse     Bruno Costa  Marina Alves  2025-11-20  FINALIZADO

=== LISTA APÓS A ATUALIZAÇÃO ===
2  App Mobile  ...  FINALIZADO
```

**Mostre o trecho do código, se houver tempo:**

```java
public Projeto atualizarEstado(int id, EstadoProjeto novoEstado) {
    List<Projeto> projetos = lerTodos();
    Projeto alvo = projetos.stream()
        .filter(p -> p.getId() == id)
        .findFirst()
        .orElseThrow(...);
    alvo.setEstado(novoEstado);
    gravar(projetos);
    return alvo;
}
```

**Fala de fechamento:**

> “A leitura e a gravação usam `Files.readAllLines` e `Files.writeString`.
> Também há testes automatizados cobrindo leitura, atualização, inclusão e
> projeto inexistente.”

**Transição:**

> “A Questão 3 troca o arquivo pelo banco H2, mas mantém a mesma ideia de
> persistência, agora com JDBC.”

---

## 6. Questão 3 — DAO com JDBC (5:45–8:00)

**Mostre o `pom.xml`:**

```bash
grep -A3 '<dependencies>' -n pom.xml | head
grep -E 'starter-webmvc|starter-jdbc|h2|jpa' pom.xml
```

**Fala:**

> “A Questão 3 exige Spring Boot com H2 ou MySQL e **não aceita JPA**.
> O projeto usa `spring-boot-starter-jdbc`, H2 e `JdbcTemplate`, com
> `Connection` e `PreparedStatement`. Não existe nenhuma dependência de JPA
> nem anotação `@Entity`.”

**Mostre o schema:**

```bash
cat src/main/resources/schema.sql
```

**Fala:**

> “O schema tem quatro tabelas: `Projeto`, `GerenteProjeto`, `GerenteFuncional`
> e `Setor`. A tabela `Projeto` tem as colunas pedidas: id, nome, GP_ID, GF_ID,
> data de início e estado, com chaves estrangeiras para os gerentes.”

**Mostre o DAO:**

```bash
sed -n '1,140p' src/main/java/unifaj/projetos/persistencia/ProjetoDao.java
```

**Aponte os métodos:**

| Método | O que faz |
|--------|-----------|
| `incluir` | `INSERT` com `RETURN_GENERATED_KEYS` |
| `listar` | `SELECT` com `JOIN` dos gerentes e setor |
| `obter` | busca por id; lança 404 se não achar |
| `atualizar` | `UPDATE` dos dados do projeto |
| `atualizarEstado` | `UPDATE` apenas da coluna `ESTADO` |
| `excluir` | `DELETE` por id |

**Fala:**

> “O `incluir` devolve o id gerado pelo banco. O `listar` e o `obter` fazem join
> para devolver o GP, o GF e o setor completos. As validações garantem nome, GP,
> GF e data de início. Se o id não existir, o DAO lança uma exceção que o
> `ApiExceptionHandler` transforma em HTTP 404.”

**Mostre o H2 Console (opcional):**

1. Abra `http://localhost:8080/h2-console`
2. JDBC URL: `jdbc:h2:mem:projetosdb`
3. Usuário: `sa` · Senha: vazia
4. Execute:

```sql
SELECT ID, NOME, ESTADO FROM PROJETO;
```

**Fala:**

> “O banco é em memória para facilitar a apresentação nos computadores da
> faculdade. O `schema.sql` e o `data.sql` são executados automaticamente na
> inicialização.”

**Mostre o teste do DAO:**

```bash
./mvnw -q -Dtest=ProjetoDaoTest test
```

**Fala:**

> “O teste cobre incluir, listar, obter, atualizar estado, atualizar os dados,
> excluir e o caso de id inexistente.”

**Transição:**

> “Com o DAO funcionando, a Questão 4 expõe essas operações como uma API REST.”

---

## 7. Questão 4 — Interface REST (8:00–10:30)

**Mostre o controller:**

```bash
sed -n '1,120p' src/main/java/unifaj/projetos/controle/ProjetoController.java
```

**Fala:**

> “O `ProjetoController` é um `@RestController` mapeado em `/projeto`.
> Ele tem endpoints para listar, obter por id, incluir, atualizar, atualizar
> apenas o estado e excluir.”

**Tabela para citar:**

| Método | URL | Ação | Status |
|--------|-----|------|--------|
| GET | `/projeto` | listar | 200 |
| GET | `/projeto/{id}` | obter | 200 / 404 |
| POST | `/projeto` | incluir | 201 / 400 |
| PUT | `/projeto/{id}` | alterar | 200 / 404 |
| PATCH | `/projeto/{id}/estado` | alterar estado | 200 / 404 |
| DELETE | `/projeto/{id}` | excluir | 204 / 404 |

**Rode a demonstração completa:**

```bash
../evidencias/demonstracao-curl.sh
```

**Enquanto o script roda, vá narrando:**

1. **GET** — lista os 4 projetos com GP, GF e estado.
2. **POST** — inclui “Sistema de RH” como `NAO_INICIADO`, retorna **201** e id 100.
3. **GET /100** — confirma o projeto incluído.
4. **PUT** — altera nome, GP, GF, data e estado para `ATIVO`.
5. **PATCH** — finaliza o projeto.
6. **DELETE** — retorna **204**.
7. **GET /100** — retorna **404** com mensagem JSON.
8. **POST inválido** — retorna **400**.

**Mostre um comando manual, se precisar:**

```bash
curl -s http://localhost:8080/projeto | jq .
```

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

**Fala:**

> “Os erros de validação e de recurso inexistente são tratados no
> `ApiExceptionHandler`, que devolve JSON com `timestamp`, `status`, `erro` e
> `mensagem`. Por isso o POST inválido retorna 400 e o GET de id inexistente
> retorna 404.”

**Transição:**

> “A Questão 5 usa exatamente esses endpoints, mas a partir de uma interface
> HTML com `fetch`.”

---

## 8. Questão 5 — HTML com `fetch` (10:30–13:00)

**Abra:** `http://localhost:8080/`

### 8.1 Listar todos os projetos

Clique em **Listar projetos** ou abra `http://localhost:8080/projetos.html`.

**Fala:**

> “A primeira tela lista todos os projetos consumindo `GET /projeto`.
> A tabela mostra id, nome, GP, GF, data de início e o estado com cores
> diferentes. O botão ‘Finalizar’ aparece apenas para projetos que não estão
> finalizados nem cancelados.”

### 8.2 Incluir um projeto como não iniciado

Abra **Novo projeto** ou `http://localhost:8080/cadastro.html`.

Preencha:

- Nome: `Projeto Apresentação`
- GP: `Ana Souza`
- GF: `Marina Alves`
- Data: qualquer data válida
- Estado: aparece fixo como **Não iniciado**

Clique em **Cadastrar projeto**.

**Fala:**

> “O formulário carrega os GPs e GFs de `/gerente-projeto` e
> `/gerente-funcional`. Ao enviar, o JavaScript monta o JSON com
> `estado: 'NAO_INICIADO'` e chama `POST /projeto`. A mensagem de sucesso mostra
> o id gerado.”

### 8.3 Finalizar um projeto

Volte para **Listar projetos** e clique em **Finalizar** no projeto recém-criado.

**Fala:**

> “O botão chama `PATCH /projeto/{id}/estado` com o corpo
> `{ "estado": "FINALIZADO" }`. A lista é recarregada e o projeto aparece como
> finalizado.”

Também é possível demonstrar pela página **Finalizar projeto**:
selecione o projeto, clique em **Finalizar projeto** e mostre a mensagem.

### 8.4 Mostre o código `fetch`

Abra `src/main/resources/static/js/api.js` e aponte:

```javascript
finalizarProjeto(id) {
  return requisitar(`${BASE}/${id}/estado`, json({
    method: "PATCH",
    body: JSON.stringify({ estado: "FINALIZADO" })
  }));
}
```

**Fala:**

> “Todas as páginas compartilham o mesmo módulo `api.js`. Ele centraliza as
> chamadas `fetch`, o tratamento de erro e a formatação de datas e estados.”

**Transição:**

> “Para fechar, a Questão 6 modela o padrão Observer, sem implementação,
> para notificar o gerente funcional quando um projeto muda.”

---

## 9. Questão 6 — Padrão Observer (13:00–14:45)

**Abra:** `diagramas/questao-6-observer.png`

### 9.1 Fala de abertura

> “A Questão 6 pede somente a modelagem do padrão Observer. O objetivo é que
> a classe `Projeto`, registrada em um DAO, notifique uma
> `GerenteFuncionalSession`, que por sua vez atualiza o `GerenteFuncional`.”

### 9.2 Aponte os participantes

| Papel | Classe | Responsabilidade |
|-------|--------|------------------|
| Subject | `Subject` | guarda a lista de observadores e dispara as notificações |
| ConcreteSubject | `Projeto` | ao alterar o estado, chama `notificarObservadores()` |
| Observer | `Observador` (interface) | define `atualizar(projeto)` |
| ConcreteObserver | `GerenteFuncionalSession` | recebe a alteração e atualiza o gerente |
| Repositório | `ProjetoDao` | salva o projeto e registra o observer |
| Destinatário | `GerenteFuncional` | recebe a notificação |

### 9.3 Explique o fluxo

**Fala:**

> “O fluxo é: o `ProjetoDao` salva o projeto e registra a
> `GerenteFuncionalSession` como observadora. Quando o projeto muda de estado,
> ele chama `notificarObservadores()`. A sessão recebe `atualizar(projeto)` e
> chama `receberNotificacao` no `GerenteFuncional`. Assim o gerente funcional
> fica sabendo das alterações sem o projeto conhecer diretamente a classe
> concreta do gerente.”

### 9.4 Enfatize

> “Aqui é só modelagem, como o enunciado pede. Não há implementação do Observer
> no código da aplicação; o que existe é o diagrama de classes.”

---

## 10. Encerramento (14:45–15:15)

**Fala final:**

> “Resumindo: a Questão 1 tem o diagrama com 9 classes de negócio mais a
> enumeração, duas heranças, cardinalidades, dois controllers/DAOs e as páginas HTML. A Questão 2 lê e
> atualiza o CSV. A Questão 3 tem o DAO JDBC com H2, sem JPA. A Questão 4 expõe
> o CRUD REST e foi demonstrada com curl. A Questão 5 tem a interface HTML com
> `fetch` para listar, incluir como não iniciado e finalizar. E a Questão 6 tem
> o diagrama do Observer. Os 14 testes automatizados passam.”
>
> “Obrigado. Fico à disposição para perguntas.”

**Se quiser mostrar a prova dos testes:**

```bash
./mvnw test
```

Resultado esperado:

```text
Tests run: 14, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## 11. Perguntas prováveis — respostas curtas

**1. Por que você não usou JPA?**
> Porque o enunciado proíbe JPA. Usei JDBC puro com `JdbcTemplate`,
> `PreparedStatement` e SQL explícito.

**2. Por que H2 em memória?**
> Para não depender de instalação e configuração nos computadores da faculdade.
> O `schema.sql` e o `data.sql` criam e populam o banco automaticamente.
> Para MySQL bastaria trocar a URL, o driver e o dialect; o DAO continuaria
> usando JDBC.

**3. Qual a diferença entre PUT e PATCH?**
> O `PUT /projeto/{id}` atualiza todos os dados do projeto.
> O `PATCH /projeto/{id}/estado` atualiza somente o estado, que é o usado
> na finalização da Questão 5.

**4. Onde está a herança no diagrama?**
> Em `Pessoa`, que é superclasse de `GerenteProjeto`, `GerenteFuncional` e
> `Colaborador`; e em `Relatorio`, superclasse de `RelatorioProjetos`.

**5. Quantas classes de negócio existem?**
> Nove classes mais a enumeração `EstadoProjeto`: Pessoa, GerenteProjeto,
> GerenteFuncional, Colaborador, Setor, Projeto, Alocacao, Relatorio e
> RelatorioProjetos. Sem contar HTML, controllers e DAOs.

**6. Como o sistema sabe quantas pessoas trabalham no projeto?**
> Pela classe `Alocacao`, que liga `Projeto` e `Colaborador` e registra as horas
> semanais. A cardinalidade `Projeto 1 — 0..* Alocacao` permite várias pessoas
> por projeto.

**7. O que acontece se eu tentar incluir um projeto sem nome ou sem GP/GF?**
> O DAO valida e lança uma exceção de regra de negócio; o
> `ApiExceptionHandler` devolve HTTP 400 com mensagem JSON.

**8. O que acontece ao buscar um id inexistente?**
> O DAO lança `RecursoNaoEncontradoException` e o handler devolve HTTP 404.

**9. Como funciona o Observer?**
> `Projeto` é o subject, mantém uma lista de `Observador`. Quando o estado muda,
> notifica a `GerenteFuncionalSession`, que atualiza o `GerenteFuncional`.
> O `ProjetoDao` registra o observer. É apenas modelagem.

**10. Por que as páginas HTML aparecem no diagrama de classes?**
> Porque o item d da Questão 1 pede as páginas como objetos modelados,
> associadas aos controllers, e estes aos DAOs.

**11. Por que o projeto foi gerado no Spring Initializr?**
> Para usar a estrutura oficial do Spring Boot, com Maven Wrapper e dependências
> corretas. O Initializr gerou o `ProjetosApiApplication`, o `pom.xml`, o `mvnw`
> e a estrutura `src/main/java` e `src/test/java`; depois migrei o código da
> avaliação para essa estrutura.

**12. Os dados permanecem após reiniciar?**
> Não, porque o H2 está em memória. A cada inicialização o `schema.sql` e o
> `data.sql` recriam os dados. Isso é intencional para a demonstração.
> Para persistir, basta usar H2 em arquivo ou MySQL.

**13. Quantos testes existem?**
> Quatorze: 5 do CSV, 4 do DAO, 4 da REST e 1 de carregamento do contexto Spring.

---

## 12. Plano B — se algo der errado

### A aplicação não sobe

```bash
# Verifique se a porta está ocupada
lsof -i :8080

# Rode os testes para mostrar que o código está correto
./mvnw test

# Suba em outra porta
./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

Se não subir de jeito nenhum, use as evidências já gravadas:

- `evidencias/testes.txt`
- `evidencias/questao-2-arquivo.txt`
- `evidencias/questao-4-rest.txt`
- `evidencias/questao-5-interacao.txt`
- capturas `evidencias/questao-5-*.png`

### O H2 Console não conecta

Confirme:

- URL: `jdbc:h2:mem:projetosdb`
- Usuário: `sa`
- Senha: em branco
- Driver: `org.h2.Driver`

### O navegador não carrega a lista

```bash
curl -s http://localhost:8080/projeto | jq .
curl -s http://localhost:8080/gerente-funcional | jq .
curl -s http://localhost:8080/gerente-projeto | jq .
```

Se o `curl` funciona, o problema é só no navegador; recarregue com `Ctrl+F5`.

### O CSV foi alterado e você quer voltar ao original

```bash
cp ../Projetos.csv /tmp/Projetos.csv
# ou, no repositório:
git checkout -- ../Projetos.csv
```

### A demonstração de curl falhou no meio

Rode novamente; o script cria um novo id e exclui no final. Se necessário,
reinicie a aplicação para restaurar o banco em memória e rode de novo.

---

## 13. Cola rápida de comandos

```bash
# Entrar no projeto
cd /home/rod/Work/unifaj/2026-2/poo/avaliacao-substitutiva/projetos-api

# Testes
./mvnw test

# Aplicação
./mvnw spring-boot:run

# Q2 — CSV
cp ../Projetos.csv /tmp/Projetos.csv
./mvnw -q compile exec:java -Dexec.args="/tmp/Projetos.csv"

# Q4 — REST
../evidencias/demonstracao-curl.sh

# Apenas o DAO
./mvnw -q -Dtest=ProjetoDaoTest test
```

**URLs úteis:**

| O quê | URL |
|-------|-----|
| Página inicial | `http://localhost:8080/` |
| Listar projetos | `http://localhost:8080/projetos.html` |
| Novo projeto | `http://localhost:8080/cadastro.html` |
| Finalizar projeto | `http://localhost:8080/finalizar.html` |
| API de projetos | `http://localhost:8080/projeto` |
| H2 Console | `http://localhost:8080/h2-console` |

---

## 14. Mapa da nota — o que cada questão comprova

| Item | O que será mostrado | Onde |
|------|---------------------|------|
| 1a | 9 classes de negócio + enumeração, com atributos | diagrama Q1 / pacote `modelo` |
| 1b | Controllers e DAOs para Projeto e GerenteFuncional | diagrama Q1 / `controle` e `persistencia` |
| 1c | Associações com cardinalidade + 2 heranças | diagrama Q1 |
| 1d | HTML → Controller → DAO | diagrama Q1 + Q5 |
| 2 | Ler CSV e atualizar estado | demo `Questao2Demo` |
| 3 | DAO JDBC CRUD com H2, sem JPA | `ProjetoDao` + `schema.sql` + H2 |
| 4 | REST CRUD demonstrado | `demonstracao-curl.sh` |
| 5 | HTML com fetch: listar, incluir, finalizar | páginas + `api.js` |
| 6 | Diagrama Observer | diagrama Q6 |

**Boa apresentação!**
