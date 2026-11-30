package br.edu.exemplo.servico;

import br.edu.exemplo.dados.LeitorDadosCsv;
import br.edu.exemplo.modelo.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.*;

public class GerenciadorEventos {
    private final List<Evento> eventos = new ArrayList<>();
    private final List<ModalidadeEvento> modalidades = new ArrayList<>();
    private final List<Venda> vendas = new ArrayList<>();

    public List<Evento> getEventos() { return List.copyOf(eventos); }
    public List<Venda> getVendas() { return List.copyOf(vendas); }

    public Evento buscarEvento(String id) {
        return eventos.stream().filter(e -> e.getId().equals(id)).findFirst().orElse(null);
    }

    public ModalidadeEvento buscarModalidade(String id) {
        return modalidades.stream().filter(m -> m.getEventoId().equals(id)).findFirst().orElse(null);
    }

    public void cadastrarEvento(Evento evento, ModalidadeEvento modalidade) {
        if (buscarEvento(evento.getId()) != null) {
            throw new IllegalArgumentException("Já existe um evento com esse ID.");
        }
        if (modalidade == null || !evento.getId().equals(modalidade.getEventoId())
                || modalidade.getLimitePromocional() > evento.getCapacidade()) {
            throw new IllegalArgumentException("Configuração promocional inválida.");
        }
        eventos.add(evento);
        modalidades.add(modalidade);
    }

    public List<Venda> listarVendasPorEvento(String id) {
        return vendas.stream().filter(v -> v.getEvento().getId().equals(id)).toList();
    }

    private List<Ingresso> ingressosDoEvento(String id) {
        List<Ingresso> ingressos = new ArrayList<>();
        for (Venda venda : listarVendasPorEvento(id)) {
            ingressos.addAll(venda.getIngressos());
        }
        return ingressos;
    }

    public int quantidadeVendida(String id) {
        return ingressosDoEvento(id).size();
    }

    public int consultarDisponibilidade(String id) {
        return buscarEvento(id).getCapacidade() - quantidadeVendida(id);
    }

    public int consultarDisponibilidadePromocional(String id) {
        long vendidos = ingressosDoEvento(id).stream()
                .filter(i -> i.getTipo() == TipoIngresso.PROMOCIONAL).count();
        int restante = buscarModalidade(id).getLimitePromocional() - (int) vendidos;
        return Math.min(restante, consultarDisponibilidade(id));
    }

    public List<Evento> listarEventosFuturos() {
        return eventos.stream().filter(e -> !e.isPassado()).toList();
    }

    public List<Evento> listarEventosPassados() {
        return eventos.stream().filter(e -> e.isPassado()).toList();
    }

    public BigDecimal calcularArrecadacaoTotal(String id) {
        return listarVendasPorEvento(id).stream().map(Venda::calcularValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public double percentualOcupacao(String id) {
        return 100.0 * quantidadeVendida(id) / buscarEvento(id).getCapacidade();
    }

    public long quantidadeEntradaAntecipada(String id) {
        return ingressosDoEvento(id).stream().filter(Ingresso::permiteEntradaAntecipada).count();
    }

    public void registrarVenda(Venda venda) {
        registrarVenda(venda, false);
    }

    private void registrarVenda(Venda venda, boolean cargaInicial) {
        Evento evento = venda.getEvento();
        String id = evento.getId();
        if (evento != buscarEvento(id) || venda.getModalidadeEvento() != buscarModalidade(id)) {
            throw new IllegalArgumentException("Evento não cadastrado ou configuração inválida.");
        }
        if (evento.isPassado(venda.getDataHora()) || (!cargaInicial && evento.isPassado())) {
            throw new IllegalArgumentException("O evento já começou ou passou.");
        }
        Set<String> ids = new HashSet<>();
        for (Venda v : vendas) {
            if (v.getId().equals(venda.getId())) throw new IllegalArgumentException("ID de venda repetido.");
            for (Ingresso i : v.getIngressos()) ids.add(i.getId());
        }
        List<Ingresso> ingressos = venda.getIngressos();
        if (ingressos.isEmpty()) throw new IllegalArgumentException("Adicione pelo menos um ingresso.");
        if (ingressos.size() > consultarDisponibilidade(id)) {
            throw new IllegalArgumentException("Não há vagas suficientes.");
        }
        Set<String> cpfs = new HashSet<>();
        int promocionais = 0;
        for (Ingresso i : ingressos) {
            if (!cpfs.add(i.getParticipanteCpf())) throw new IllegalArgumentException("CPF repetido na venda.");
            if (!ids.add(i.getId())) throw new IllegalArgumentException("ID de ingresso repetido.");
            if (i.getTipo() == TipoIngresso.PROMOCIONAL) promocionais++;
        }
        if (promocionais > consultarDisponibilidadePromocional(id)) {
            throw new IllegalArgumentException("Cota promocional insuficiente.");
        }
        venda.marcarRegistrada();
        vendas.add(venda);
    }

    public void carregarDadosIniciais() throws IOException {
        if (!eventos.isEmpty()) throw new IllegalStateException("Dados já carregados.");
        Map<String, ModalidadeEvento> configuracoes = new HashMap<>();
        for (var m : LeitorDadosCsv.lerModalidades(Path.of("dados/modalidades_evento.csv"))) {
            if (configuracoes.containsKey(m.eventoId())) throw new IllegalArgumentException("Configuração duplicada.");
            configuracoes.put(m.eventoId(), new ModalidadeEvento(m.eventoId(), m.descontoPromocionalPercentual(), m.limitePromocional()));
        }
        for (var e : LeitorDadosCsv.lerEventos(Path.of("dados/eventos.csv"))) {
            Evento evento = new Evento(e.id(), e.titulo(), e.descricao(), e.data(), e.local(), e.capacidade(), e.precoBase(), e.horarioInicio());
            cadastrarEvento(evento, configuracoes.remove(e.id()));
        }
        if (!configuracoes.isEmpty()) throw new IllegalArgumentException("Configuração sem evento.");
        Map<String, Venda> vendasCsv = new LinkedHashMap<>();
        for (var v : LeitorDadosCsv.lerVendas(Path.of("dados/vendas.csv"))) {
            if (vendasCsv.containsKey(v.id())) throw new IllegalArgumentException("Venda duplicada.");
            Venda venda = new Venda(v.id(), buscarEvento(v.eventoId()), v.comprador(), v.dataHora(), buscarModalidade(v.eventoId()));
            vendasCsv.put(v.id(), venda);
        }
        for (var i : LeitorDadosCsv.lerIngressos(Path.of("dados/ingressos.csv"))) {
            Venda venda = vendasCsv.get(i.vendaId());
            if (venda == null) throw new IllegalArgumentException("Ingresso sem venda.");
            TipoIngresso tipo = TipoIngresso.valueOf(i.modalidade());
            venda.adicionarIngresso(tipo.criarIngresso(i.id(), i.participanteNome(), i.participanteCpf(), i.justificativa()));
        }
        for (Venda venda : vendasCsv.values()) registrarVenda(venda, true);
    }
}
