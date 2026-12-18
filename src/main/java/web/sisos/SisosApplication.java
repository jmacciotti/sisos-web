package web.sisos;

import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import jakarta.annotation.PostConstruct;

@SpringBootApplication
public class SisosApplication {

	public static void main(String[] args) {
		SpringApplication.run(SisosApplication.class, args);
	}

	@PostConstruct
    public void init() {
        // Business rules compare against "today", which must be the local date in Brazil.
        TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo"));
    }

}
