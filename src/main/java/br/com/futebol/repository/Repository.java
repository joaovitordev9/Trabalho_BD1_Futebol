package br.com.futebol.repository;

import java.util.List;

/**
 * Contrato do CRUD. Cada repository (Time, Jogador, Partida)
 * implementa esta interface com o SQL da sua tabela.
 */
public interface Repository<T> {

    void inserir(T objeto);

    void alterar(T objeto);

    void excluir(int id);

    T buscarPorId(int id);   // retorna null se não encontrar

    List<T> listar();
}
