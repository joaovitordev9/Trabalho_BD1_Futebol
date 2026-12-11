package br.com.futebol.view;

import br.com.futebol.model.Time;

public class MenuTimes extends Submenu {

    public MenuTimes(Console console) {
        super(console);
    }

    @Override
    public void abrir() {
        switch (escolherOpcao("Times")) {
            case 1 -> imprimir(timeRepository.listar());
            case 2 -> inserir();
            case 3 -> alterar();
            case 4 -> excluir(timeRepository, "time");
            default -> { }
        }
    }

    private void inserir() {
        Time time = new Time(
                console.lerTexto("Nome"),
                console.lerTexto("Apelido", null),   // ENTER grava NULL
                console.lerTexto("Cidade"),
                console.lerTexto("Estádio", null),
                console.lerData("Data de fundação", null));
        timeRepository.inserir(time);
        System.out.println("Inserido: " + time);
    }

    private void alterar() {
        Time time = timeRepository.buscarPorId(console.lerInt("Id do time"));
        if (time == null) { System.out.println("Time não encontrado."); return; }
        System.out.println("(ENTER mantém o valor atual)");
        time.setNome(console.lerTexto("Nome", time.getNome()));
        time.setApelido(console.lerTexto("Apelido", time.getApelido()));
        time.setCidade(console.lerTexto("Cidade", time.getCidade()));
        time.setEstadio(console.lerTexto("Estádio", time.getEstadio()));
        time.setDataFundacao(console.lerData("Data de fundação", time.getDataFundacao()));
        timeRepository.alterar(time);
        System.out.println("Alterado: " + time);
    }
}
