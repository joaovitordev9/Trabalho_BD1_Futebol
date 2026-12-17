# CRUD Futebol: Cruzeiro (Java + MySQL)

CRUD em Java (JDBC) das tabelas **time**, **jogador** e **partida**, com 12 relatórios.
O banco vem povoado com os ídolos do Cruzeiro.

## Estrutura

```
crud-futebol/
├── pom.xml                         → dependência do driver MySQL (mysql-connector-j)
├── Documentacao - CRUD Futebol.docx → documentação completa do trabalho
├── CasosdeUso/
│   ├── casos-de-uso.pdf            → UC01 a UC05, com o diagrama
│   └── casos-de-uso.png / .drawio  → diagrama de casos de uso (imagem e editável)
├── Der/
│   └── der.png / .drawio           → DER, modelo conceitual (imagem e editável)
├── ModeloLogico/
│   └── modelo-logico.png / .drawio → modelo lógico: tabelas, tipos, PK e FK
├── sql/
│   ├── 01_schema.sql               → cria o banco cruzeiro_db e as tabelas
│   ├── 02_povoamento.sql           → 12 times, 30 jogadores, 15 partidas
│   └── 03_consultas.sql            → as 12 consultas com a frase explicativa
└── src/main/java/br/com/futebol/
    ├── Main.java
    ├── database/ConexaoMySQL.java  → URL, usuário e senha do banco
    ├── model/                      → Time, Jogador, Partida, Consulta, Posicao (enum)
    ├── repository/
    │   ├── Repository.java         → interface: inserir, alterar, excluir, buscarPorId, listar
    │   ├── TimeRepository.java     → implements Repository<Time>
    │   ├── JogadorRepository.java  → implements Repository<Jogador>
    │   ├── PartidaRepository.java  → implements Repository<Partida>
    │   ├── RelatorioRepository.java → um método com SQL para cada um dos 12 relatórios
    │   └── RepositoryException.java
    └── view/
        ├── Menu.java               → menu principal, só escolhe o submenu
        ├── Submenu.java            → base: Console e auxiliares (listar, excluir, lerTime)
        ├── MenuTimes.java
        ├── MenuJogadores.java
        ├── MenuPartidas.java
        ├── MenuRelatorios.java
        └── Console.java            → leitura do teclado
```

O SQL dos relatórios fica em `RelatorioRepository.java`, do mesmo jeito que nos outros
repositories. O arquivo `sql/03_consultas.sql` tem as mesmas consultas, para a documentação
e para rodar no Workbench. Se você alterar uma consulta, altere nos dois lugares.

## Como rodar

1. No MySQL (Workbench ou terminal), execute na ordem: `01_schema.sql` e `02_povoamento.sql`.
2. Em `ConexaoMySQL.java`, ajuste `USUARIO` e `SENHA`.
3. Abra a pasta no IntelliJ como projeto Maven. Ele baixa o driver sozinho.
4. Rode `Main`.

## Casos de uso

![Diagrama de casos de uso](CasosdeUso/casos-de-uso.png)

UC01 CRUD Time, UC02 CRUD Jogador, UC03 CRUD Partida, UC04 Emitir Relatório e
UC05 Validar Time (incluído por UC02 e UC03). A descrição de cada um está em
[`CasosdeUso/casos-de-uso.pdf`](CasosdeUso/casos-de-uso.pdf); a documentação completa, em
`Documentacao - CRUD Futebol.docx`.

## Modelo

![DER: Time, Jogador e Partida](Der/der.png)

![Modelo lógico: tabelas com tipos, PK e FK](ModeloLogico/modelo-logico.png)

- **time** (1) —— (N) **jogador**: `jogador.time_id` → `time.id`
- **time** (1) —— (N) **partida** como mandante: `partida.mandante_id` → `time.id`
- **time** (1) —— (N) **partida** como visitante: `partida.visitante_id` → `time.id`

O estádio não fica em `partida`, porque ele é sempre o estádio do mandante. Guardar
os dois criaria uma dependência transitiva e quebraria a 3FN. Os gols ficam `NULL`
enquanto a partida não foi disputada.

## Consultas

| # | Tipo | O que faz |
|---|------|-----------|
| 1 | Junção | Lista todos os jogadores com o nome, a cidade e o estádio do time. |
| 2 | Junção | Mostra as partidas com mandante, visitante, placar e estádio (junta `time` duas vezes). |
| 3 | Junção | Lista os jogadores estrangeiros com o time e a cidade. |
| 4 | Group by | Conta quantos jogadores do Cruzeiro há em cada posição. |
| 5 | Group by | Por competição: partidas disputadas, total e média de gols. |
| 6 | Group by + Having | Times com pelo menos 2 jogos em casa, gols marcados e média como mandante. |
| 7 | Datas | Idade atual de cada jogador do Cruzeiro (`TIMESTAMPDIFF`). |
| 8 | Datas | Partidas do Cruzeiro em 2025 com dia da semana e mês por extenso (`YEAR`, `DAYNAME`, `MONTHNAME`). |
| 9 | Datas | Próximas partidas e quantos dias faltam (`DATEDIFF`, `CURDATE`). |
| 10 | Aninhada | Jogador mais velho do Cruzeiro (`MIN` em subconsulta). |
| 11 | Aninhada | Times que nunca enfrentaram o Cruzeiro (`NOT IN` + `UNION`). |
| 12 | Aninhada | Partidas com mais gols que a média geral. |

## Observações sobre os dados

- Os times e as datas de fundação são reais.
- Os jogadores são ídolos reais, cada um cadastrado no clube em que virou ídolo. A data de
  nascimento do Ruy Cabeção ficou `NULL` porque não é conhecida.
- As **partidas são fictícias**: existem só para os relatórios terem o que mostrar.
- O resultado da consulta 9 depende da data de hoje. Depois de abril de 2027 ela passa a
  retornar vazio, a menos que você cadastre partidas futuras.
