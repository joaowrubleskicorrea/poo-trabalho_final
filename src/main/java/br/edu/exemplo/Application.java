package br.edu.exemplo;

import br.edu.exemplo.servico.GerenciadorEventos;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import java.io.IOException;

@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    public GerenciadorEventos gerenciadorEventos() throws IOException {
        GerenciadorEventos gerenciador = new GerenciadorEventos();
        gerenciador.carregarDadosIniciais();
        return gerenciador;
    }
}
