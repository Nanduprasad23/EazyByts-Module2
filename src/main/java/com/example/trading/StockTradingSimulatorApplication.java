package com.example.trading;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StockTradingSimulatorApplication {

	public static void main(String[] args) {
		SpringApplication.run(StockTradingSimulatorApplication.class, args);
		System.out.println("💹 Stock Trading Simulator started on http://localhost:8080");
	}

}
