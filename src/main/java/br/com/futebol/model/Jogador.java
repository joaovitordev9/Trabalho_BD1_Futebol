package br.com.futebol.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Jogador {

    private Integer id;
    private String nome;
    private Posicao posicao;
    private LocalDate dataNascimento;
    private String nacionalidade;
    private Time time; // associação: o jogador pertence a um time

    public Jogador() {
    }

    public Jogador(String nome, Posicao posicao, LocalDate dataNascimento, String nacionalidade, Time time) {
        this.nome = nome;
        this.posicao = posicao;
        this.dataNascimento = dataNascimento;
        this.nacionalidade = nacionalidade;
        this.time = time;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Posicao getPosicao() { return posicao; }
    public void setPosicao(Posicao posicao) { this.posicao = posicao; }

    public LocalDate getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }

    public String getNacionalidade() { return nacionalidade; }
    public void setNacionalidade(String nacionalidade) { this.nacionalidade = nacionalidade; }

    public Time getTime() { return time; }
    public void setTime(Time time) { this.time = time; }

    @Override
    public String toString() {
        String nascimento = dataNascimento == null ? "-"
                : dataNascimento.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        return String.format("[%d] %s - %s | %s | nasc.: %s | Time: %s",
                id, nome, posicao, nacionalidade, nascimento,
                time == null ? "-" : time.getNome());
    }
}
