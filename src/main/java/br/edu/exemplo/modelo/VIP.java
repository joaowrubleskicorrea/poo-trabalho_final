package br.edu.exemplo.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class VIP extends Ingresso {
    public VIP(String id, String nome, String cpf) { super(id, nome, cpf, ""); }

    @Override
    public BigDecimal calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento) {
        return evento.getPrecoBase().multiply(new BigDecimal("1.50")).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean permiteEntradaAntecipada() { return true; }

    @Override
    public TipoIngresso getTipo() { return TipoIngresso.VIP; }
}
