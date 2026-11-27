package br.edu.exemplo.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.math.RoundingMode;

public class Evento {
    private final String id;
    private final String titulo;
    private final String descricao;
    private final LocalDate data;
    private final String local;
    private final int capacidade;
    private final BigDecimal precoBase;
    private final LocalTime horarioInicio;

    public Evento(String id, String titulo, String descricao, LocalDate data,
                  String local, int capacidade, BigDecimal precoBase, LocalTime horarioInicio) {
        if (id.isBlank() || titulo.isBlank() || descricao.isBlank() || local.isBlank()
                || data == null || horarioInicio == null || precoBase == null) {
            throw new IllegalArgumentException("Preencha todos os dados do evento.");
        }
        if (capacidade <= 0 || precoBase.signum() < 0) {
            throw new IllegalArgumentException("Capacidade ou preço inválido.");
        }
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.data = data;
        this.local = local;
        this.capacidade = capacidade;
        this.precoBase = precoBase.setScale(2, RoundingMode.HALF_UP);
        this.horarioInicio = horarioInicio;
    }

    public String getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public LocalDate getData() { return data; }
    public String getLocal() { return local; }
    public int getCapacidade() { return capacidade; }
    public BigDecimal getPrecoBase() { return precoBase; }
    public LocalTime getHorarioInicio() { return horarioInicio; }
    public LocalDateTime getInicio() { return LocalDateTime.of(data, horarioInicio); }
    public boolean isPassado() { return isPassado(LocalDateTime.now()); }
    public boolean isPassado(LocalDateTime referencia) { return !getInicio().isAfter(referencia); }

    @Override
    public String toString() { return id + " - " + titulo; }
}
