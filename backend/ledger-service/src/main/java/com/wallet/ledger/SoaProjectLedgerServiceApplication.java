package com.wallet.ledger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
public class SoaProjectLedgerServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(SoaProjectLedgerServiceApplication.class, args);
	}

}
