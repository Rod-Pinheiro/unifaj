// Exercicio 2 - MongoDB
// Executar: docker cp mongo-exercicio-2.js mongodb:/tmp/ && docker exec mongodb mongosh -u admin -p admin123 --authenticationDatabase admin --quiet /tmp/mongo-exercicio-2.js

// Nome do banco de dados
db = db.getSiblingDB("aps2");

// ---------------------------------------------------------------------------
// 2.1 - Criar a collection curso
// ---------------------------------------------------------------------------
print("\n===== 2.1 - Criar a collection curso =====");
db.curso.drop(); // garante que o script pode ser executado mais de uma vez
db.createCollection("curso");
printjson(db.getCollectionNames());

// ---------------------------------------------------------------------------
// 2.2 - Inserir 8 cursos
// ---------------------------------------------------------------------------
print("\n===== 2.2 - Inserir 8 cursos =====");
printjson(db.curso.insertMany([
  { nome: "Administração",                        tipo_formacao: "superior",      pago_gratuito: "pago",     tempo_duracao: 8,  idioma: "português" },
  { nome: "Análise e Desenvolvimento de Sistemas", tipo_formacao: "superior",      pago_gratuito: "gratuito", tempo_duracao: 6,  idioma: "português" },
  { nome: "Engenharia de Software",                tipo_formacao: "superior",      pago_gratuito: "pago",     tempo_duracao: 10, idioma: "inglês" },
  { nome: "Design Digital",                        tipo_formacao: "técnico",       pago_gratuito: "gratuito", tempo_duracao: 4,  idioma: "português" },
  { nome: "Inglês Básico",                         tipo_formacao: "livre",         pago_gratuito: "gratuito", tempo_duracao: 2,  idioma: "inglês" },
  { nome: "Espanhol Intensivo",                    tipo_formacao: "livre",         pago_gratuito: "pago",     tempo_duracao: 3,  idioma: "espanhol" },
  { nome: "Pós-graduação em Data Science",         tipo_formacao: "pós-graduação", pago_gratuito: "pago",     tempo_duracao: 9,  idioma: "português" },
  { nome: "Logística",                             tipo_formacao: "técnico",       pago_gratuito: "gratuito", tempo_duracao: 7,  idioma: "espanhol" }
]));

// ---------------------------------------------------------------------------
// 2.3 - Cursos gratuitos, do maior para o menor tempo de duracao
// ---------------------------------------------------------------------------
print("\n===== 2.3 - Cursos gratuitos (tempo_duracao decrescente) =====");
printjson(db.curso.find({ pago_gratuito: "gratuito" }).sort({ tempo_duracao: -1 }).toArray());

// ---------------------------------------------------------------------------
// 2.4 - Cursos com duracao entre 6 e 10 semestres, ordenados pelo idioma A-Z
// ---------------------------------------------------------------------------
print("\n===== 2.4 - Duracao entre 6 e 10, ordenado por idioma (A-Z) =====");
printjson(db.curso.find({ tempo_duracao: { $gte: 6, $lte: 10 } }).sort({ idioma: 1 }).toArray());

// ---------------------------------------------------------------------------
// 2.5 - Idioma portugues OU tipo de formacao livre, ordenado por nome (A-Z)
// ---------------------------------------------------------------------------
print("\n===== 2.5 - Idioma portugues OU formacao livre, ordenado por nome =====");
printjson(db.curso.find({
  $or: [
    { idioma: "português" },
    { tipo_formacao: "livre" }
  ]
}).sort({ nome: 1 }).toArray());

// ---------------------------------------------------------------------------
// 2.6 - Agrupar por tipo de formacao e somar o tempo de duracao
// ---------------------------------------------------------------------------
print("\n===== 2.6 - Soma do tempo de duracao por tipo de formacao =====");
printjson(db.curso.aggregate([
  {
    $group: {
      _id: "$tipo_formacao",
      total_duracao: { $sum: "$tempo_duracao" }
    }
  },
  { $sort: { _id: 1 } }
]).toArray());

// ---------------------------------------------------------------------------
// 2.7 - Buscar somente o nome do curso e o tempo de duracao
// ---------------------------------------------------------------------------
print("\n===== 2.7 - Somente nome e tempo_duracao =====");
printjson(db.curso.find({}, { _id: 0, nome: 1, tempo_duracao: 1 }).toArray());

// ---------------------------------------------------------------------------
// 2.8 - duracao < 4 OU duracao = 9 OU (gratuito e idioma portugues)
// ---------------------------------------------------------------------------
print("\n===== 2.8 - Condicoes compostas (tempo_duracao decrescente) =====");
printjson(db.curso.find({
  $or: [
    { tempo_duracao: { $lt: 4 } },
    { tempo_duracao: 9 },
    { $and: [ { pago_gratuito: "gratuito" }, { idioma: "português" } ] }
  ]
}).sort({ tempo_duracao: -1 }).toArray());

// ---------------------------------------------------------------------------
// 2.9 - Agrupar por idioma e calcular a media do tempo de duracao
// ---------------------------------------------------------------------------
print("\n===== 2.9 - Media do tempo de duracao por idioma =====");
printjson(db.curso.aggregate([
  {
    $group: {
      _id: "$idioma",
      media_duracao: { $avg: "$tempo_duracao" }
    }
  },
  { $sort: { _id: 1 } }
]).toArray());

// ---------------------------------------------------------------------------
// 2.10 - Criar a collection disciplina
// ---------------------------------------------------------------------------
print("\n===== 2.10 - Criar a collection disciplina =====");
db.disciplina.drop();
db.createCollection("disciplina");
printjson(db.getCollectionNames());

// ---------------------------------------------------------------------------
// 2.11 - Inserir 3 ementas (nome do curso, nome da disciplina, carga horaria)
// ---------------------------------------------------------------------------
print("\n===== 2.11 - Inserir 3 ementas =====");
printjson(db.disciplina.insertMany([
  { nome_curso: "Análise e Desenvolvimento de Sistemas", nome_disciplina: "Banco de Dados",           carga_horaria: 80 },
  { nome_curso: "Análise e Desenvolvimento de Sistemas", nome_disciplina: "Programação Web",          carga_horaria: 64 },
  { nome_curso: "Engenharia de Software",                nome_disciplina: "Engenharia de Requisitos", carga_horaria: 48 }
]));

// ---------------------------------------------------------------------------
// 2.12 - Todos os cursos com as disciplinas correspondentes (left join)
// ---------------------------------------------------------------------------
print("\n===== 2.12 - Cursos e suas disciplinas (\$lookup) =====");
printjson(db.curso.aggregate([
  {
    $lookup: {
      from: "disciplina",
      localField: "nome",
      foreignField: "nome_curso",
      as: "disciplinas"
    }
  },
  { $sort: { nome: 1 } }
]).toArray());
