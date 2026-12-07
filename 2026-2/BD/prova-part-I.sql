drop database if exists aps2;
create database if not exists aps2;

use aps2;

-- 1.1

create table diretor(
    id int primary key auto_increment not null,
    nome varchar(100) not null,
    pais_origem varchar(50) not null,
    quantidade_premios int not null
);

create table filme(
    id int primary key auto_increment not null,
    titulo varchar(50) not null,
    genero varchar(50) not null,
    ano int not null,
    id_diretor int not null,
    foreign key (id_diretor) references diretor(id)
);

create table avaliacao(
    id int primary key auto_increment not null,
    avaliador varchar(50) not null,
    nota int not null,
    comentario varchar(250) not null,
    id_filme int not null,
    foreign key (id_filme) references filme(id)
);

-- 1.2

insert into diretor (nome, pais_origem, quantidade_premios) values
('Ana', 'País A', 5),
('Bruno', 'País B', 10),
('Carla', 'País C', 15);

-- 1.3

insert into filme (titulo, genero, ano, id_diretor) values
('Filme 1', 'Gênero A', 2001, 1),
('Filme 2', 'Gênero B', 2005, 2),
('Filme 3', 'Gênero A', 2010, 2),
('Filme 4', 'Gênero C', 2012, 3),
('Filme 5', 'Gênero B', 2018, 3),
('Filme 6', 'Gênero A', 2021, 3);

-- 1.4

select
    d.nome as diretor,
    f.titulo as filme
from diretor d
inner join filme f on f.id_diretor = d.id;

-- 1.5

select
    d.nome as diretor,
    f.titulo as filme_mais_novo,
    f.ano
from diretor d
inner join filme f on f.id_diretor = d.id
inner join (
    select id_diretor, max(ano) as maior_ano
    from filme
    group by id_diretor
) mais_novo
    on mais_novo.id_diretor = f.id_diretor
   and mais_novo.maior_ano = f.ano
order by d.nome asc;

-- 1.6

select
    d.nome as diretor,
    COUNT(f.id) as total_filmes
from diretor d
left join filme f on f.id_diretor = d.id
group by d.id, d.nome;

-- 1.7

create or replace view todos_filmes as
select
    d.id as id_diretor,
    d.nome as diretor,
    f.titulo as titulo,
    f.genero as genero,
    f.ano as ano
from diretor d
inner join filme f on f.id_diretor = d.id;

-- 1.8

select
    vw.id_diretor,
    vw.diretor,
    vw.titulo,
    vw.genero,
    vw.ano,
    d.quantidade_premios
from todos_filmes vw
inner join diretor d on d.id = vw.id_diretor
order by vw.diretor asc, vw.ano desc;

-- 1.9

with estatisticas as (
    select id_diretor, min(ano) as ano_mais_antigo
    from filme
    group by id_diretor
    having count(*) > 1
)
select
    d.nome as diretor,
    f.titulo as filme_mais_antigo,
    f.ano
from estatisticas e
inner join diretor d on d.id = e.id_diretor
inner join filme f on f.id_diretor = e.id_diretor and f.ano = e.ano_mais_antigo;

-- 1.10
drop user if exists 'avaliador'@'localhost';
create user 'avaliador'@'localhost' identified by '123456';

-- 1.11
grant select on aps2.* to 'avaliador'@'localhost';
grant insert, update on aps2.avaliacao to 'avaliador'@'localhost';