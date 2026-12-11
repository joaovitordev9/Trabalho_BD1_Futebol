package br.com.futebol.model;

/** Um relatório do menu: número, categoria e frase explicativa. O SQL fica no RelatorioRepository. */
public class Consulta {

    private Integer numero;
    private String categoria;
    private String descricao;

    public Consulta() {
    }

    public Consulta(Integer numero, String categoria, String descricao) {
        this.numero = numero;
        this.categoria = categoria;
        this.descricao = descricao;
    }

    public Integer getNumero() { return numero; }
    public void setNumero(Integer numero) { this.numero = numero; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    @Override
    public String toString() {
        return String.format("%2d - %s", numero, descricao);
    }
}
