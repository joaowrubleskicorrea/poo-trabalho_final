package br.edu.exemplo.modelo;

public class ModalidadeEvento {
    private final String eventoId;
    private final int descontoPromocionalPercentual;
    private final int limitePromocional;

    public ModalidadeEvento(String eventoId, int descontoPromocionalPercentual, int limitePromocional) {
        this.eventoId = eventoId;
        if (descontoPromocionalPercentual < 0 || descontoPromocionalPercentual > 100) {
            throw new IllegalArgumentException("O desconto deve estar entre 0 e 100%.");
        }
        if (limitePromocional < 0) throw new IllegalArgumentException("A cota não pode ser negativa.");
        this.descontoPromocionalPercentual = descontoPromocionalPercentual;
        this.limitePromocional = limitePromocional;
    }

    public String getEventoId() { return eventoId; }
    public int getDescontoPromocionalPercentual() { return descontoPromocionalPercentual; }
    public int getLimitePromocional() { return limitePromocional; }
}
