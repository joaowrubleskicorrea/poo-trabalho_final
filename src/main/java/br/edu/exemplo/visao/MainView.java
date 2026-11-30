package br.edu.exemplo.visao;

import br.edu.exemplo.modelo.*;
import br.edu.exemplo.servico.GerenciadorEventos;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.*;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.router.Route;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Route("")
public class MainView extends VerticalLayout {
    private final GerenciadorEventos gerenciador;
    private final VerticalLayout conteudo = new VerticalLayout();

    public MainView(GerenciadorEventos gerenciador) {
        this.gerenciador = gerenciador;
        add(new H2("Sistema de Eventos e Ingressos"), new HorizontalLayout(
                new Button("Eventos", e -> mostrar(telaEventos())),
                new Button("Cadastrar evento", e -> mostrar(telaCadastro())),
                new Button("Nova venda", e -> mostrar(telaVenda())),
                new Button("Consultar vendas", e -> mostrar(telaVendas()))), conteudo);
        mostrar(telaEventos());
    }

    private void mostrar(VerticalLayout tela) {
        conteudo.removeAll();
        conteudo.add(tela);
    }

    private ComboBox<Evento> selecionarEvento() {
        ComboBox<Evento> combo = new ComboBox<>("Evento");
        combo.setItems(gerenciador.getEventos());
        combo.setItemLabelGenerator(Evento::getTitulo);
        return combo;
    }

    private String disponibilidade(Evento evento) {
        String id = evento.getId();
        return "Vagas: " + gerenciador.consultarDisponibilidade(id)
                + " | Promocionais: " + gerenciador.consultarDisponibilidadePromocional(id);
    }

    private Grid<Ingresso> gradeIngressos() {
        Grid<Ingresso> grid = new Grid<>(Ingresso.class, false);
        grid.addColumn(Ingresso::getId).setHeader("ID");
        grid.addColumn(Ingresso::getParticipanteNome).setHeader("Participante");
        grid.addColumn(Ingresso::getParticipanteCpf).setHeader("CPF");
        grid.addColumn(Ingresso::getTipo).setHeader("Modalidade");
        grid.addColumn(Ingresso::getJustificativa).setHeader("Justificativa");
        grid.setHeight("250px");
        return grid;
    }

    private VerticalLayout telaEventos() {
        Grid<Evento> grid = new Grid<>(Evento.class, false);
        grid.addColumn(Evento::getId).setHeader("ID");
        grid.addColumn(Evento::getTitulo).setHeader("Título");
        grid.addColumn(Evento::getData).setHeader("Data");
        grid.addColumn(Evento::getHorarioInicio).setHeader("Horário");
        grid.addColumn(Evento::getLocal).setHeader("Local");
        grid.addColumn(Evento::getCapacidade).setHeader("Capacidade");
        grid.addColumn(Evento::getPrecoBase).setHeader("Preço-base (R$)");
        grid.setItems(gerenciador.getEventos());
        grid.setHeight("300px");
        ComboBox<String> filtro = new ComboBox<>("Filtrar eventos");
        filtro.setItems("Todos", "Futuros", "Passados");
        filtro.setValue("Todos");
        filtro.addValueChangeListener(e -> {
            if ("Futuros".equals(e.getValue())) grid.setItems(gerenciador.listarEventosFuturos());
            else if ("Passados".equals(e.getValue())) grid.setItems(gerenciador.listarEventosPassados());
            else grid.setItems(gerenciador.getEventos());
        });
        VerticalLayout detalhes = new VerticalLayout(new Paragraph("Selecione um evento para ver os detalhes e as consultas."));
        grid.asSingleSelect().addValueChangeListener(e -> {
            detalhes.removeAll();
            Evento evento = e.getValue();
            if (evento == null) return;
            String id = evento.getId();
            ModalidadeEvento modalidade = gerenciador.buscarModalidade(id);
            detalhes.add(new Paragraph(evento.getDescricao()),
                    new Paragraph("Desconto promocional: " + modalidade.getDescontoPromocionalPercentual() + "% | Cota: " + modalidade.getLimitePromocional()),
                    new Paragraph(disponibilidade(evento)),
                    new Paragraph("Ingressos vendidos: " + gerenciador.quantidadeVendida(id)),
                    new Paragraph("Arrecadação: R$ " + gerenciador.calcularArrecadacaoTotal(id)),
                    new Paragraph("Ocupação: " + String.format("%.2f%%", gerenciador.percentualOcupacao(id))),
                    new Paragraph("Participantes com entrada antecipada (60 min): " + gerenciador.quantidadeEntradaAntecipada(id)));
        });
        return new VerticalLayout(filtro, grid, detalhes);
    }

    private VerticalLayout telaCadastro() {
        TextField id = new TextField("ID");
        TextField titulo = new TextField("Título");
        TextField descricao = new TextField("Descrição");
        TextField local = new TextField("Local");
        DatePicker data = new DatePicker("Data");
        TimePicker horario = new TimePicker("Horário");
        IntegerField capacidade = new IntegerField("Capacidade");
        BigDecimalField preco = new BigDecimalField("Preço-base (R$)");
        IntegerField desconto = new IntegerField("Desconto promocional (%)");
        IntegerField limite = new IntegerField("Cota promocional");
        Button cadastrar = new Button("Cadastrar", e -> {
            try {
                if (capacidade.getValue() == null || desconto.getValue() == null || limite.getValue() == null) {
                    throw new IllegalArgumentException("Preencha capacidade, desconto e cota.");
                }
                Evento evento = new Evento(id.getValue().trim(), titulo.getValue(), descricao.getValue(), data.getValue(), local.getValue(), capacidade.getValue(), preco.getValue(), horario.getValue());
                ModalidadeEvento modalidade = new ModalidadeEvento(evento.getId(), desconto.getValue(), limite.getValue());
                gerenciador.cadastrarEvento(evento, modalidade);
                Notification.show("Evento cadastrado!");
                mostrar(telaEventos());
            } catch (IllegalArgumentException ex) {
                Notification.show(ex.getMessage());
            }
        });
        return new VerticalLayout(new FormLayout(id, titulo, descricao, local, data, horario,
                capacidade, preco, desconto, limite), cadastrar);
    }

    private VerticalLayout telaVenda() {
        ComboBox<Evento> evento = selecionarEvento();
        TextField comprador = new TextField("Comprador");
        Paragraph vagas = new Paragraph();
        evento.addValueChangeListener(e -> vagas.setText(e.getValue() == null ? "" : disponibilidade(e.getValue())));
        TextField nome = new TextField("Nome do participante");
        TextField cpf = new TextField("CPF (11 dígitos)");
        TextField justificativa = new TextField("Justificativa (meia-entrada)");
        ComboBox<TipoIngresso> tipo = new ComboBox<>("Modalidade");
        tipo.setItems(TipoIngresso.values());
        tipo.setValue(TipoIngresso.INTEIRA);
        List<Ingresso> ingressos = new ArrayList<>();
        Grid<Ingresso> grid = gradeIngressos();
        Button adicionar = new Button("Adicionar ingresso", e -> {
            try {
                if (tipo.getValue() == null) throw new IllegalArgumentException("Escolha uma modalidade.");
                Ingresso ingresso = tipo.getValue().criarIngresso(UUID.randomUUID().toString(), nome.getValue(), cpf.getValue(), justificativa.getValue());
                ingressos.add(ingresso);
                grid.setItems(ingressos);
                nome.clear();
                cpf.clear();
                justificativa.clear();
            } catch (IllegalArgumentException ex) {
                Notification.show(ex.getMessage());
            }
        });
        Button remover = new Button("Remover selecionado", e -> {
            ingressos.remove(grid.asSingleSelect().getValue());
            grid.setItems(ingressos);
        });
        Button registrar = new Button("Registrar venda", e -> {
            try {
                if (evento.getValue() == null) throw new IllegalArgumentException("Escolha um evento.");
                Evento ev = evento.getValue();
                Venda venda = new Venda(UUID.randomUUID().toString(), ev, comprador.getValue(), LocalDateTime.now(), gerenciador.buscarModalidade(ev.getId()));
                for (Ingresso ingresso : ingressos) venda.adicionarIngresso(ingresso);
                gerenciador.registrarVenda(venda);
                Notification.show("Venda registrada! Total: R$ " + venda.calcularValorTotal());
                mostrar(telaVenda());
            } catch (IllegalArgumentException ex) {
                Notification.show(ex.getMessage());
            }
        });
        return new VerticalLayout(new FormLayout(evento, comprador), vagas,
                new FormLayout(nome, cpf, tipo, justificativa), adicionar, grid,
                new HorizontalLayout(remover, registrar));
    }

    private VerticalLayout telaVendas() {
        ComboBox<Evento> evento = selecionarEvento();
        Paragraph vagas = new Paragraph();
        Grid<Venda> grid = new Grid<>(Venda.class, false);
        grid.addColumn(Venda::getId).setHeader("ID");
        grid.addColumn(v -> v.getEvento().getTitulo()).setHeader("Evento");
        grid.addColumn(Venda::getComprador).setHeader("Comprador");
        grid.addColumn(Venda::getDataHora).setHeader("Data e hora");
        grid.addColumn(Venda::calcularValorTotal).setHeader("Total (R$)");
        grid.setItems(gerenciador.getVendas());
        grid.setHeight("300px");
        Grid<Ingresso> ingressos = gradeIngressos();
        evento.addValueChangeListener(e -> {
            Evento ev = e.getValue();
            grid.deselectAll();
            grid.setItems(ev == null ? gerenciador.getVendas() : gerenciador.listarVendasPorEvento(ev.getId()));
            vagas.setText(ev == null ? "" : disponibilidade(ev));
        });
        evento.setClearButtonVisible(true);
        grid.asSingleSelect().addValueChangeListener(e -> {
            Venda venda = e.getValue();
            ingressos.setItems(venda == null ? List.of() : venda.getIngressos());
            if (venda != null) vagas.setText(disponibilidade(venda.getEvento()));
        });
        return new VerticalLayout(evento, vagas, grid, new Paragraph("Ingressos da venda selecionada"), ingressos);
    }
}
