-- 10) Criar o database prova2 e as tabelas transportadora, motorista e entrega

drop database if exists prova2;
create database if not exists prova2;
use prova2;

create table transportadora (
    id int primary key auto_increment,
    nome varchar(100),
    cidade varchar(80)
);

create table motorista (
    id int primary key auto_increment,
    nome varchar(100),
    cpf varchar(11),
    id_transportadora int,
    foreign key (id_transportadora) references transportadora(id)
);

create table entrega (
    id int primary key auto_increment,
    destino varchar(80),
    valor decimal(9,2),
    id_motorista int,
    foreign key (id_motorista) references motorista(id)
);

-- 11) Inserir 2x transportadora, 5x motorista e 8x entrega.
-- Obs.: Deixe 1 motorista sem nenhuma entrega associada. (0,1 ponto)

insert into transportadora (nome, cidade) values
('Trans Brasil', 'São Paulo'),
('Rápida Cargo', 'Curitiba');

insert into motorista (nome, cpf, id_transportadora) values
('Ana', '11111111111', 1),
('Bruno', '22222222222', 1),
('Carla', '33333333333', 2),
('Diego', '44444444444', 2),
('Elena', '55555555555', 1);

insert into entrega (destino, valor, id_motorista) values
('Curitiba', 300.00, 1),
('Londrina', 150.00, 1),
('Maringá', 800.00, 2),
('Joinville', 500.00, 2),
('São Paulo', 1200.00, 3),
('Santos', 200.00, 3),
('Campinas', 950.00, 4),
('Recife', 100.00, 4);

-- 12) Buscar o nome de todas as transportadoras e o nome de todos os motoristas.
-- Ordenar o resultado pelo nome do motorista. (0,1 ponto)

select
    t.nome as transportadora,
    m.nome as motorista
from transportadora t
cross join motorista m
order by m.nome asc;

-- 13) Criar uma VIEW com as seguintes informações: nome do motorista, nome da
-- transportadora e destino da entrega, considerando somente as entregas cujo valor
-- seja maior que R$ 250,00. (0,25 ponto)

create or replace view vw_motorista_transportadora_entrega as
select
    m.nome as motorista,
    t.nome as transportadora,
    e.destino as destino
from entrega e
join motorista m on m.id = e.id_motorista
join transportadora t on t.id = m.id_transportadora
where e.valor > 250.00;

-- 14) Selecionar o nome de todos os motoristas que não aparecem na VIEW criada no
-- item 13.
-- Obs.: Deve utilizar a VIEW na query. (0,25 ponto)

select distinct
    m.nome as motorista
from motorista m
where m.nome not in (select vw.motorista from vw_motorista_transportadora_entrega vw)
order by m.nome asc;

-- 15) Criar uma TRIGGER para a tabela entrega. Essa trigger deve executar BEFORE
-- INSERT e verificar se o valor informado é maior que zero. Se for maior que zero,
-- permitir a inserção. Caso contrário, impedir a inserção e apresentar uma mensagem
-- de erro. (0,4 ponto)

DELIMITER //

create trigger trg_entrega_bi_valor
before insert on entrega
for each row
begin
    if new.valor <= 0 then
        signal sqlstate '45000'
            set message_text = 'Erro: o valor da entrega deve ser maior que zero';
    end if;
end//

DELIMITER ;

-- Testando a trigger com uma entrega de valor zero (a inserção deve ser impedida)

insert into entrega (destino, valor, id_motorista) values ('Sorocaba', 0.00, 5);

-- 16) Criar uma TRIGGER para a tabela entrega. Essa trigger deve executar AFTER
-- INSERT e criar uma nova transportadora com o nome 'TRA' + destino da entrega
-- inserida. (0,4 ponto)

DELIMITER //

create trigger trg_entrega_ai_transportadora
after insert on entrega
for each row
begin
    insert into transportadora (nome, cidade)
    values (CONCAT('TRA', new.destino), new.destino);
end//

DELIMITER ;

-- Testando a trigger com uma entrega válida (deve criar a transportadora 'TRASorocaba')

insert into entrega (destino, valor, id_motorista) values ('Sorocaba', 400.00, 5);

-- 17) Criar uma FUNCTION chamada motorista_entregas que recebe como parâmetro o
-- id do motorista e retorna, em um único texto: nome do motorista + ' - ' + quantidade de
-- entregas (0,4 ponto)

DELIMITER //

create function motorista_entregas(p_id_motorista int)
returns varchar(200)
deterministic
reads sql data
begin
    declare v_nome varchar(100);
    declare v_total int;

    select nome
    into v_nome
    from motorista
    where id = p_id_motorista;

    select COUNT(*)
    into v_total
    from entrega
    where id_motorista = p_id_motorista;

    return CONCAT(v_nome, ' - ', v_total);
end//

DELIMITER ;

-- Buscando o resultado da função para o motorista 1 (Ana)

select motorista_entregas(1) as motorista_entregas;

-- 18) Criar uma STORED PROCEDURE que recebe como parâmetros de entrada o
-- nome da transportadora, o nome do motorista e o destino da entrega. A procedure
-- deve inserir essas informações nas tabelas transportadora, motorista e entrega. Para
-- os campos que não forem recebidos por parâmetro, utilizar valores fixos definidos
-- dentro da procedure.
-- Obs.: As FKs não podem receber valores fixos. O id_transportadora e o id_motorista
-- devem ser obtidos a partir dos registros realmente inseridos/localizados nas tabelas.
-- (0,4 ponto)

DELIMITER //

create procedure sp_cadastrar_entrega(
    in p_nome_transportadora varchar(100),
    in p_nome_motorista varchar(100),
    in p_destino varchar(80)
)
begin
    declare v_id_transportadora int;
    declare v_id_motorista int;
    declare v_cidade varchar(80) default 'São Paulo';
    declare v_cpf varchar(11) default '00000000000';
    declare v_valor decimal(9,2) default 500.00;

    -- Insere a transportadora e recupera o id gerado
    insert into transportadora (nome, cidade)
    values (p_nome_transportadora, v_cidade);

    set v_id_transportadora = LAST_INSERT_ID();

    -- Insere o motorista vinculado à transportadora criada
    insert into motorista (nome, cpf, id_transportadora)
    values (p_nome_motorista, v_cpf, v_id_transportadora);

    set v_id_motorista = LAST_INSERT_ID();

    -- Insere a entrega com a FK obtida da tabela motorista
    insert into entrega (destino, valor, id_motorista)
    values (p_destino, v_valor, v_id_motorista);
end//

DELIMITER ;

call sp_cadastrar_entrega('Trans Sul', 'Felipe', 'Bauru');

-- 19) Inventar uma QUERY de SELECT que utilize uma SUBQUERY.
-- 19.1) o que a query principal faz.
-- 19.2) o que a subquery faz.
-- Obs.: O item somente será corrigido se houver corretamente o comentário. (0,3 ponto)

select
    m.nome as motorista,
    COUNT(e.id) as entregas_acima_da_media
from motorista m
join entrega e on e.id_motorista = m.id
where e.valor > (select AVG(e2.valor) from entrega e2)
group by m.id, m.nome
order by m.nome;

-- 19.1) A query principal busca o nome de cada motorista e mostra, para cada um
-- deles, a quantidade de entregas com valor acima da média de todas as entregas.

-- 19.2) A subquery calcula a média do valor de todas as entregas da tabela entrega.

-- 19.1) A query principal mostra o nome do motorista e quantas entregas ele fez
-- com valor acima da média de todas as entregas.

-- 19.2) A subquery calcula a média do valor de todas as entregas.



-- 20) Inventar uma STORED PROCEDURE que receba 1 parâmetro de entrada e 1
-- parâmetro de saída. A procedure deve realizar alguma consulta ou processamento
-- utilizando o parâmetro de entrada e devolver o resultado pelo parâmetro de saída.
-- Deixe comentado:
-- 20.1) o que a stored procedure faz.
-- 20.2) o que representa o parâmetro de entrada.
-- 20.3) o que representa o parâmetro de saída.
-- Obs.: O item só será corrigido se houver corretamente o comentário. (0,3 ponto)

DELIMITER //

create procedure sp_total_entregas_motorista(
    in p_id_motorista int,
    out p_total int
)
begin
    select COUNT(*)
    into p_total
    from entrega
    where id_motorista = p_id_motorista;
end//

DELIMITER ;

call sp_total_entregas_motorista(1, @total);

select @total as total_entregas_motorista_1;

-- 20.1) A procedure busca o total de entregas realizadas pelo motorista que o id é
-- informado no parâmetro de entrada e devolve esse total pelo parâmetro de saída.

-- 20.2) p_id_motorista: id do motorista cujas entregas serão contadas.

-- 20.3) p_total: recebe o número de entregas encontrado na consulta.

-- 20.1) A procedure conta quantas entregas o motorista tem e devolve esse total.

-- 20.2) p_id_motorista: id do motorista que será procurado.

-- 20.3) p_total: recebe a quantidade de entregas encontrada.

