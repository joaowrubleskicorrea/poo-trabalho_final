package br.edu.exemplo.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Venda {
    private final String id;
    private final Evento evento;
    private final String comprador;
    private final LocalDateTime dataHora;
    private final ModalidadeEvento modalidadeEvento;
    private final List<Ingresso> ingressos = new ArrayList<>();
    private boolean registrada;

    public Venda(String id, Evento evento, String comprador, LocalDateTime dataHora,
                 ModalidadeEvento modalidadeEvento) {
        if (id.isBlank() || comprador.isBlank() || evento == null || dataHora == null || modalidadeEvento == null) {
            throw new IllegalArgumentException("Preencha os dados da venda.");
        }
        this.id = id;
        this.evento = evento;
        this.comprador = comprador;
        this.dataHora = dataHora;
        this.modalidadeEvento = modalidadeEvento;
    }

    public String getId() { return id; }
    public Evento getEvento() { return evento; }
    public String getComprador() { return comprador; }
    public LocalDateTime getDataHora() { return dataHora; }
    public ModalidadeEvento getModalidadeEvento() { return modalidadeEvento; }
    public List<Ingresso> getIngressos() { return List.copyOf(ingressos); }

    public void adicionarIngresso(Ingresso ingresso) {
        if (registrada) throw new IllegalStateException("Venda já registrada.");
        ingressos.add(ingresso);
    }

    public void marcarRegistrada() { registrada = true; }

    public BigDecimal calcularValorTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (Ingresso ingresso : ingressos) {
            total = total.add(ingresso.calcularPreco(evento, modalidadeEvento));
        }
        return total;
    }
}
