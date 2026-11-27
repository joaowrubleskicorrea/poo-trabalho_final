package br.edu.exemplo.modelo;

import java.math.BigDecimal;

public class Inteira extends Ingresso {
    public Inteira(String id, String nome, String cpf) { super(id, nome, cpf, ""); }

    @Override
    public BigDecimal calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento) {
        return evento.getPrecoBase();
    }

    @Override
    public boolean permiteEntradaAntecipada() { return false; }

    @Override
    public TipoIngresso getTipo() { return TipoIngresso.INTEIRA; }
}
