package br.com.leonardo.financebot;

import org.springframework.boot.SpringApplication;

public class TestFinanceBotApplication {

	public static void main(String[] args) {
		SpringApplication.from(FinanceBotApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
