package br.com.futebol.view;

import br.com.futebol.model.Time;
import br.com.futebol.repository.Repository;
import br.com.futebol.repository.TimeRepository;

import java.util.List;

/** Base dos submenus: guarda o Console e os auxiliares que todos usam. */
public abstract class Submenu {

    protected final Console console;
    protected final Repository<Time> timeRepository = new TimeRepository();

    protected Submenu(Console console) {
        this.console = console;
    }

    /** Mostra o submenu e executa a opção escolhida. */
    public abstract void abrir();

    protected int escolherOpcao(String titulo) {
        System.out.println("\n--- " + titulo + " ---");
        System.out.println("1 - Listar  2 - Inserir  3 - Alterar  4 - Excluir  0 - Voltar");
        return console.lerInt("Opção");
    }

    /** Lê o id de um time e confere se ele existe. ENTER mantém o atual (na alteração). */
    protected Time lerTime(String rotulo, Time atual) {
        while (true) {
            Integer id = atual == null
                    ? Integer.valueOf(console.lerInt(rotulo))
                    : console.lerIntOpcional(rotulo, atual.getId());
            Time time = timeRepository.buscarPorId(id);
            if (time != null) return time;
            System.out.println("  Time não encontrado. Veja os ids em Times > Listar.");
        }
    }

    protected void excluir(Repository<?> repository, String nome) {
        int id = console.lerInt("Id do " + nome);
        Object objeto = repository.buscarPorId(id);
        if (objeto == null) {
            System.out.println("Não encontrado.");
            return;
        }
        System.out.println(objeto);
        if (console.confirmar("Confirma a exclusão?")) {
            repository.excluir(id);
            System.out.println("Excluído.");
        }
    }

    protected void imprimir(List<?> itens) {
        if (itens.isEmpty()) System.out.println("(nenhum registro)");
        itens.forEach(System.out::println);
    }
}
