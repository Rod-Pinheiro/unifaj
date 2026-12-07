-- 1.12 - usuário: avaliador | executa: SIM
insert into avaliacao (avaliador, nota, comentario, id_filme) values
('Avaliador 1', 8, 'Comentário 1', 1),
('Avaliador 2', 6, 'Comentário 2', 2),
('Avaliador 3', 9, 'Comentário 3', 3);

-- 1.13 - usuário: avaliador | executa: SIM
select
    d.nome as diretor,
    f.titulo as filme
from diretor d
inner join filme f on f.id_diretor = d.id
left join avaliacao a on a.id_filme = f.id
where a.id is null;

-- 1.14 - usuário: avaliador | executa: NÃO
insert into filme (titulo, genero, ano, id_diretor)
values ('Filme 7', 'Gênero B', 2023, 2);

-- 1.15 - usuário: avaliador | executa: SIM
update avaliacao set nota = 1 where id = 1;

-- 1.16 - usuário: avaliador | executa: NÃO
delete from avaliacao where id = 1;

-- 1.17 - usuário: avaliador | executa: NÃO
create or replace view filme_avaliacao as
select
    d.nome as diretor,
    f.titulo as filme,
    round(avg(a.nota), 2) as media_nota
from diretor d
inner join filme f on f.id_diretor = d.id
inner join avaliacao a on a.id_filme = f.id
group by d.id, d.nome, f.id, f.titulo;

-- 1.18 - usuário: avaliador | executa: SIM
select
    d.nome as diretor,
    count(a.id) as total_avaliacoes
from diretor d
left join filme f on f.id_diretor = d.id
left join avaliacao a on a.id_filme = f.id
group by d.id, d.nome;
