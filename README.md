# Sistema de Gestão de Eventos e Ingressos

Trabalho final da disciplina de Programação Orientada a Objetos, desenvolvido em Java com Vaadin.

## Como executar

Abra o projeto pelo GitHub Codespaces e execute no terminal:

```bash
mvn spring-boot:run
```

Após iniciar, acesse a porta 8080 na aba Ports.

## Modelagem

Dividimos o código em quatro pacotes: modelo, servico, dados e visao, separando as classes do sistema, as regras de negócio, a leitura dos CSVs e a interface.

Criamos uma classe abstrata Ingresso, da qual herdam as quatro modalidades. Utilizamos polimorfismo no cálculo dos preços e na entrada antecipada, além de listas e Streams para realizar as consultas.

Os dados iniciais são carregados pelos CSVs e armazenados em memória.

## Decisões do projeto

- Os IDs das vendas e dos ingressos são gerados automaticamente.
- Os preços são arredondados para duas casas decimais.
- As vendas são permitidas somente antes do início do evento.
- Na leitura dos CSVs, é considerada a data original da venda.
- O desconto promocional varia de 0 a 100% e a cota não ultrapassa a capacidade do evento.

## Integrantes

- João Wrubleski Corrêa
- Luccas Cassol Buriol