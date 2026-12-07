
drop database if exists prova1;
create database if not exists prova1;
use prova1;

create table cliente (
	id int primary key auto_increment,
    nome varchar(100),
    email varchar(100),
    cidade varchar(75)
);

create table instrumento (
	id int primary key auto_increment,
    nome varchar(100),
    categoria varchar(50),
    preco decimal(9,2),
    id_cliente int,
    foreign key (id_cliente) references cliente(id)
);

-- 2) Inserir 3x cliente e 6x instrumento. Inserir 1x cliente que não tenha nenhum
-- instrumento associado. (0,1 ponto)
insert into cliente (nome, email, cidade) values
('Ana', 'ana@email.com', 'Campinas'),
('Bruno', 'bruno@email.com', 'Santos'),
('Carla', 'carla@email.com', 'Curitiba'),
('Diego', 'diego@email.com', 'Recife');

insert into instrumento (nome, categoria, preco, id_cliente) values
('Violão', 'Cordas', 450.00, 1),
('Teclado', 'Cordas', 1200.00, 1),
('Bateria', 'Percussão', 2500.00, 2),
('Saxofone', 'Sopro', 1800.00, 2),
('Flauta', 'Sopro', 320.00, 3),
('Piano', 'Cordas', 3500.00, 3);

-- 3) Selecionar o nome do cliente, o nome do instrumento e a categoria do instrumento,
-- ordenando o resultado pelo nome do cliente de A até Z e pelo nome do instrumento de
-- Z até A. (0,1 ponto)

select
    c.nome as cliente,
    i.nome as instrumento,
    i.categoria as categoria
from cliente c
inner join instrumento i on i.id_cliente = c.id
order by c.nome asc, i.nome desc;

-- 4) Realizar um FULL JOIN entre cliente e instrumento, apresentando o nome do
-- cliente e o nome do instrumento. (0,25 ponto)

select
    c.nome as cliente,
    i.nome as instrumento
from cliente c
left join instrumento i on i.id_cliente = c.id

union all

select
    c.nome as cliente,
    i.nome as instrumento
from cliente c
right join instrumento i on i.id_cliente = c.id
where c.id is null

order by cliente, instrumento;

-- 5) Selecionar em uma única coluna o nome de todos os clientes e o nome de todos os
-- instrumentos. Ordenar o resultado de A até Z. (0,25 ponto)

select nome
from cliente
union
select nome
from instrumento
order by nome asc;

-- 6) Selecionar o nome do instrumento, o preço e, em uma terceira coluna, escrever
-- 'Econômico' se o instrumento possuir preço menor que R$ 500,00, 'Intermediário' se
-- possuir preço entre R$ 500,00 e R$ 2000,00 e 'Premium' se possuir preço maior que
-- R$ 2000,00. (0,25 ponto)

select
    nome,
    preco,
    case
        when preco < 500.00 then 'Econômico'
        when preco between 500.00 and 2000.00 then 'Intermediário'
        else 'Premium'
    end as classificacao
from instrumento
order by nome;

-- 7) Selecionar o nome do cliente que possui 2 ou mais instrumentos associados. (0,25
-- ponto)

select
    c.nome as cliente,
    COUNT(i.id) as total_instrumentos
from cliente c
join instrumento i on i.id_cliente = c.id
group by c.id, c.nome
having COUNT(i.id) >= 2
order by c.nome;

-- 8) Utilizando o WITH, crie uma informação temporária com as colunas nomeadas:
-- cliente e instrumento. As informações devem ser respectivamente o nome do cliente e
-- o nome do instrumento com o preço maior do que R$ 1000,00. Selecionar todas as
-- informações da informação temporária. (0,4 ponto)

with clientes_instrumentos as (
    select
        c.nome as cliente,
        i.nome as instrumento
    from cliente c
    inner join instrumento i on i.id_cliente = c.id
    where i.preco > 1000.00
)
select cliente, instrumento
	from clientes_instrumentos;

-- 9) Criar uma VIEW com as seguintes informações: nome do cliente, nome do
-- instrumento, categoria e preço. (0,25 ponto)
 
 
create view vw_cliente_instrumento as
select
    c.nome as cliente,
    i.nome as instrumento,
    i.categoria as categoria,
    i.preco as preco
from cliente c
join instrumento i on i.id_cliente = c.id;

-- select cliente, instrumento, categoria, preco
-- from vw_cliente_instrumento
-- order by cliente, instrumento;

