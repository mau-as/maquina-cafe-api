package br.usp.each.maquinacafe.config;
import br.usp.each.maquinacafe.service.MachineService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration public class DataInitializer { @Bean CommandLineRunner init(MachineService service){return args->service.initialize();} }
