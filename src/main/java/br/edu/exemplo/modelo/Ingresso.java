package br.edu.exemplo.modelo;

import java.math.BigDecimal;

public abstract class Ingresso {
    protected final String id;
    protected final String participanteNome;
    protected final String participanteCpf;
    protected final String justificativa;

    protected Ingresso(String id, String participanteNome, String participanteCpf, String justificativa) {
        if (id.isBlank() || participanteNome.isBlank() || !participanteCpf.matches("[0-9]{11}")) {
            throw new IllegalArgumentException("Informe o nome e um CPF de 11 dígitos.");
        }
        this.id = id;
        this.participanteNome = participanteNome;
        this.participanteCpf = participanteCpf;
        this.justificativa = justificativa;
    }

    public abstract BigDecimal calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento);
    public abstract boolean permiteEntradaAntecipada();
    public abstract TipoIngresso getTipo();

    public String getId() { return id; }
    public String getParticipanteNome() { return participanteNome; }
    public String getParticipanteCpf() { return participanteCpf; }
    public String getJustificativa() { return justificativa; }
}
