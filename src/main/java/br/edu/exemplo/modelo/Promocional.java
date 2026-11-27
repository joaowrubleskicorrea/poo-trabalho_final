package br.edu.exemplo.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Promocional extends Ingresso {
    public Promocional(String id, String nome, String cpf) { super(id, nome, cpf, ""); }

    @Override
    public BigDecimal calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento) {
        BigDecimal fator = BigDecimal.valueOf(100 - modalidadeEvento.getDescontoPromocionalPercentual()).movePointLeft(2);
        return evento.getPrecoBase().multiply(fator).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean permiteEntradaAntecipada() { return false; }

    @Override
    public TipoIngresso getTipo() { return TipoIngresso.PROMOCIONAL; }
}
