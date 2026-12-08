MERGE INTO Setor (ID, NOME, DESCRICAO) KEY (ID) VALUES
  (1, 'Tecnologia', 'Desenvolvimento de software e infraestrutura'),
  (2, 'Pessoas', 'Gestão de pessoas e cultura'),
  (3, 'Operações', 'Processos e operações internas');

MERGE INTO GerenteProjeto (ID, NOME, EMAIL, PORTFOLIO) KEY (ID) VALUES
  (1, 'Ana Souza', 'ana.souza@empresa.com', 'Portfólio Digital'),
  (2, 'Bruno Costa', 'bruno.costa@empresa.com', 'Portfólio Corporativo');

MERGE INTO GerenteFuncional (ID, NOME, EMAIL, CARGO, SETOR_ID) KEY (ID) VALUES
  (1, 'Carlos Lima', 'carlos.lima@empresa.com', 'Gerente de Engenharia', 1),
  (2, 'Marina Alves', 'marina.alves@empresa.com', 'Gerente de Pessoas', 2);

MERGE INTO Projeto (ID, NOME, GP_ID, GF_ID, DATA_INICIO, ESTADO) KEY (ID) VALUES
  (1, 'Portal do Cliente', 1, 1, '2026-02-01', 'ATIVO'),
  (2, 'App Mobile', 1, 2, '2026-03-10', 'NAO_INICIADO'),
  (3, 'Migração ERP', 2, 1, '2026-01-15', 'ATIVO'),
  (4, 'Data Warehouse', 2, 2, '2025-11-20', 'FINALIZADO');

ALTER TABLE Setor ALTER COLUMN ID RESTART WITH 100;
ALTER TABLE GerenteProjeto ALTER COLUMN ID RESTART WITH 100;
ALTER TABLE GerenteFuncional ALTER COLUMN ID RESTART WITH 100;
ALTER TABLE Projeto ALTER COLUMN ID RESTART WITH 100;
