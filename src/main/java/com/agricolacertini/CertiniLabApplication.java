package com.agricolacertini;

import com.agricolacertini.business.service.LoadMockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CertiniLabApplication implements CommandLineRunner {

    private final LoadMockService loadMockService;

    @Autowired
    public CertiniLabApplication(LoadMockService loadMockService) {
        this.loadMockService = loadMockService;
    }

	public static void main(String[] args) {
		SpringApplication.run(CertiniLabApplication.class, args);
	}

    @Override
    public void run(String... args) throws Exception {
        //this.loadMockService.loadMockData();
    }
}
