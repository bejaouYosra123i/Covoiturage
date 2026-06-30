package tn.covoiturage.covoiturage_app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CovoiturageAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(CovoiturageAppApplication.class, args);
	}

}
