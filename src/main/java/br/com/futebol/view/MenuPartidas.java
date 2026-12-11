package br.com.futebol.view;

import br.com.futebol.model.Partida;
import br.com.futebol.repository.PartidaRepository;
import br.com.futebol.repository.Repository;

public class MenuPartidas extends Submenu {

    private final Repository<Partida> partidaRepository = new PartidaRepository();

    public MenuPartidas(Console console) {
        super(console);
    }

    @Override
    public void abrir() {
        switch (escolherOpcao("Partidas")) {
            case 1 -> imprimir(partidaRepository.listar());
            case 2 -> inserir();
            case 3 -> alterar();
            case 4 -> excluir(partidaRepository, "partida");
            default -> { }
        }
    }

    private void inserir() {
        Partida partida = new Partida(
                lerTime("Id do mandante", null),
                lerTime("Id do visitante", null),
                console.lerData("Data"),
                console.lerTexto("Competição"));
        partida.setGolsMandante(console.lerIntOpcional("Gols do mandante (ENTER se não jogou)", null));
        partida.setGolsVisitante(console.lerIntOpcional("Gols do visitante (ENTER se não jogou)", null));
        partidaRepository.inserir(partida);
        System.out.println("Inserida: " + partidaRepository.buscarPorId(partida.getId()));
    }

    private void alterar() {
        Partida partida = partidaRepository.buscarPorId(console.lerInt("Id da partida"));
        if (partida == null) { System.out.println("Partida não encontrada."); return; }
        System.out.println("(ENTER mantém o valor atual)");
        partida.setMandante(lerTime("Id do mandante", partida.getMandante()));
        partida.setVisitante(lerTime("Id do visitante", partida.getVisitante()));
        partida.setData(console.lerData("Data", partida.getData()));
        partida.setCompeticao(console.lerTexto("Competição", partida.getCompeticao()));
        partida.setGolsMandante(console.lerIntOpcional("Gols do mandante", partida.getGolsMandante()));
        partida.setGolsVisitante(console.lerIntOpcional("Gols do visitante", partida.getGolsVisitante()));
        partidaRepository.alterar(partida);
        System.out.println("Alterada: " + partidaRepository.buscarPorId(partida.getId()));
    }
}
