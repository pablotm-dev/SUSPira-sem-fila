package br.com.SUSPira_sem_fila;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {"br.com.SUSPira_sem_fila", "br.com.susfila"})
@EntityScan(basePackages = {"br.com.susfila.domain.entity"})
@EnableJpaRepositories(basePackages = {"br.com.susfila.repository"})
public class SusPiraSemFilaApplication {

	public static void main(String[] args) {
		SpringApplication.run(SusPiraSemFilaApplication.class, args);
	}

}
