package br.com.futebol.view;

import br.com.futebol.model.Jogador;
import br.com.futebol.model.Posicao;
import br.com.futebol.repository.JogadorRepository;
import br.com.futebol.repository.Repository;

public class MenuJogadores extends Submenu {

    private final Repository<Jogador> jogadorRepository = new JogadorRepository();

    public MenuJogadores(Console console) {
        super(console);
    }

    @Override
    public void abrir() {
        switch (escolherOpcao("Jogadores")) {
            case 1 -> imprimir(jogadorRepository.listar());
            case 2 -> inserir();
            case 3 -> alterar();
            case 4 -> excluir(jogadorRepository, "jogador");
            default -> { }
        }
    }

    private void inserir() {
        Jogador jogador = new Jogador(
                console.lerTexto("Nome"),
                lerPosicao(null),
                console.lerData("Data de nascimento", null),
                console.lerTexto("Nacionalidade", "Brasil"),
                lerTime("Id do time", null));
        jogadorRepository.inserir(jogador);
        System.out.println("Inserido: " + jogadorRepository.buscarPorId(jogador.getId()));
    }

    private void alterar() {
        Jogador jogador = jogadorRepository.buscarPorId(console.lerInt("Id do jogador"));
        if (jogador == null) { System.out.println("Jogador não encontrado."); return; }
        System.out.println("(ENTER mantém o valor atual)");
        jogador.setNome(console.lerTexto("Nome", jogador.getNome()));
        jogador.setPosicao(lerPosicao(jogador.getPosicao()));
        jogador.setDataNascimento(console.lerData("Data de nascimento", jogador.getDataNascimento()));
        jogador.setNacionalidade(console.lerTexto("Nacionalidade", jogador.getNacionalidade()));
        jogador.setTime(lerTime("Id do time", jogador.getTime()));
        jogadorRepository.alterar(jogador);
        System.out.println("Alterado: " + jogadorRepository.buscarPorId(jogador.getId()));
    }

    private Posicao lerPosicao(Posicao atual) {
        Posicao[] posicoes = Posicao.values();
        for (int i = 0; i < posicoes.length; i++) {
            System.out.print((i + 1) + "-" + posicoes[i] + "  ");
        }
        System.out.println();
        while (true) {
            Integer escolha = console.lerIntOpcional("Posição",
                    atual == null ? null : atual.ordinal() + 1);
            if (escolha != null && escolha >= 1 && escolha <= posicoes.length) {
                return posicoes[escolha - 1];
            }
            System.out.println("  Posição inválida.");
        }
    }
}
