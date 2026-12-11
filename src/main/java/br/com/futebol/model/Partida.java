package br.com.futebol.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Partida {

    private Integer id;
    private Time mandante;
    private Time visitante;
    private Integer golsMandante;   // null = ainda não disputada
    private Integer golsVisitante;
    private LocalDate data;
    private String competicao;

    public Partida() {
    }

    public Partida(Time mandante, Time visitante, LocalDate data, String competicao) {
        this.mandante = mandante;
        this.visitante = visitante;
        this.data = data;
        this.competicao = competicao;
    }

    public boolean isDisputada() {
        return golsMandante != null && golsVisitante != null;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Time getMandante() { return mandante; }
    public void setMandante(Time mandante) { this.mandante = mandante; }

    public Time getVisitante() { return visitante; }
    public void setVisitante(Time visitante) { this.visitante = visitante; }

    public Integer getGolsMandante() { return golsMandante; }
    public void setGolsMandante(Integer golsMandante) { this.golsMandante = golsMandante; }

    public Integer getGolsVisitante() { return golsVisitante; }
    public void setGolsVisitante(Integer golsVisitante) { this.golsVisitante = golsVisitante; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public String getCompeticao() { return competicao; }
    public void setCompeticao(String competicao) { this.competicao = competicao; }

    @Override
    public String toString() {
        String placar = isDisputada() ? golsMandante + " x " + golsVisitante : "x";
        return String.format("[%d] %s | %s | %s %s %s",
                id, data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), competicao,
                mandante.getNome(), placar, visitante.getNome());
    }
}
