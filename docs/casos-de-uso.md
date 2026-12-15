# Casos de uso

Um único ator, o Usuário, usa quatro casos de uso: manter times, manter jogadores,
manter partidas e emitir relatórios. "Manter" reúne as quatro operações do CRUD: inserir,
alterar, excluir e listar. Manter Jogador e Manter Partida incluem o caso Validar Time,
porque os dois só gravam com um time que exista.

![Diagrama de casos de uso: 1 ator, 5 casos de uso](casos-de-uso.png)

O diagrama editável está em [`casos-de-uso.drawio`](casos-de-uso.drawio) (abre no diagrams.net).

## UC01 — Manter Time

**Ator:** Usuário.
**Pré-condição:** o banco `cruzeiro_db` está criado e acessível.

**Fluxo principal (inserir):**
1. O usuário escolhe Times > Inserir.
2. O sistema pede nome, apelido, cidade, estádio e data de fundação.
3. O usuário preenche; apelido, estádio e data podem ficar em branco.
4. O sistema grava o time e mostra o registro com o id gerado.

**Fluxos alternativos:**
- Alterar: o usuário informa o id; o sistema mostra cada valor atual entre colchetes e ENTER mantém o valor.
- Excluir: o usuário informa o id; o sistema mostra o time e pede confirmação (s/n).
- Listar: o sistema mostra todos os times em ordem alfabética.

**Exceções:**
- Id inexistente: o sistema avisa "Time não encontrado".
- Nome repetido: o banco recusa pela restrição `uq_time_nome`.
- Time com jogadores ou partidas: o banco recusa a exclusão pela chave estrangeira, e o sistema avisa.

**Pós-condição:** a tabela `time` reflete a operação.

## UC02 — Manter Jogador

**Ator:** Usuário.
**Pré-condição:** existe ao menos um time cadastrado.

**Fluxo principal (inserir):**
1. O usuário escolhe Jogadores > Inserir.
2. O sistema pede nome, posição (uma lista numerada de 6 posições), data de nascimento, nacionalidade (padrão Brasil) e o id do time.
3. O sistema executa Validar Time.
4. O sistema grava o jogador e mostra o registro com o nome do time.

**Fluxos alternativos:** alterar, excluir e listar, como no UC01.

**Exceções:** posição fora da lista: o sistema pede de novo; id de jogador inexistente: "Jogador não encontrado".

**Pós-condição:** a tabela `jogador` reflete a operação.

## UC03 — Manter Partida

**Ator:** Usuário.
**Pré-condição:** existem ao menos dois times cadastrados.

**Fluxo principal (inserir):**
1. O usuário escolhe Partidas > Inserir.
2. O sistema pede o id do mandante e o do visitante e executa Validar Time para cada um.
3. O sistema pede data e competição.
4. O sistema pede os gols de cada time; ENTER nos dois deixa a partida como não disputada.
5. O sistema grava a partida e mostra o confronto com o placar.

**Fluxos alternativos:** alterar (por exemplo, lançar o placar depois do jogo), excluir e listar.

**Exceções:**
- Mandante igual ao visitante: o banco recusa pela restrição `ck_partida_times_diferentes`.
- Só um dos placares preenchido: o banco recusa pela restrição `ck_partida_placar`.

**Pós-condição:** a tabela `partida` reflete a operação.

## UC04 — Emitir Relatório

**Ator:** Usuário.
**Pré-condição:** o banco está povoado.

**Fluxo principal:**
1. O usuário escolhe Relatórios.
2. O sistema lista os 12 relatórios agrupados em Junção, Group by, Funções de data e Consultas aninhadas, cada um com sua frase explicativa.
3. O usuário digita o número do relatório.
4. O sistema executa a consulta e mostra o resultado em tabela, com o nome das colunas.

**Fluxos alternativos:** 0 volta ao menu; uma consulta sem linhas mostra "(nenhum resultado)".

**Pós-condição:** nenhuma; o relatório só lê o banco.

## UC05 — Validar Time (incluído)

O sistema lê o id digitado e busca o time. Se o time não existe, avisa "Time não
encontrado" e pede o id de novo. Na alteração, ENTER mantém o time atual.
