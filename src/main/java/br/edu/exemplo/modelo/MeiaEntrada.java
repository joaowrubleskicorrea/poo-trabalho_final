package br.edu.exemplo.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class MeiaEntrada extends Ingresso {
    public MeiaEntrada(String id, String nome, String cpf, String justificativa) {
        super(id, nome, cpf, justificativa);
        if (justificativa == null || justificativa.isBlank()) {
            throw new IllegalArgumentException("Informe a justificativa da meia-entrada.");
        }
    }

    @Override
    public BigDecimal calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento) {
        return evento.getPrecoBase().multiply(new BigDecimal("0.50")).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean permiteEntradaAntecipada() { return false; }

    @Override
    public TipoIngresso getTipo() { return TipoIngresso.MEIA_ENTRADA; }
}
