package br.com.futebol.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Time {

    private Integer id;
    private String nome;
    private String apelido;
    private String cidade;
    private String estadio;
    private LocalDate dataFundacao;

    public Time() {
    }

    public Time(Integer id) {
        this.id = id;
    }

    public Time(String nome, String apelido, String cidade, String estadio, LocalDate dataFundacao) {
        this.nome = nome;
        this.apelido = apelido;
        this.cidade = cidade;
        this.estadio = estadio;
        this.dataFundacao = dataFundacao;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getApelido() { return apelido; }
    public void setApelido(String apelido) { this.apelido = apelido; }

    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }

    public String getEstadio() { return estadio; }
    public void setEstadio(String estadio) { this.estadio = estadio; }

    public LocalDate getDataFundacao() { return dataFundacao; }
    public void setDataFundacao(LocalDate dataFundacao) { this.dataFundacao = dataFundacao; }

    @Override
    public String toString() {
        String fundacao = dataFundacao == null ? "-"
                : dataFundacao.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        return String.format("[%d] %s (%s) - %s | Estádio: %s | Fundação: %s",
                id, nome, apelido, cidade, estadio, fundacao);
    }
}
