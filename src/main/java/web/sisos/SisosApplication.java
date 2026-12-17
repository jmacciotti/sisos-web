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
        // Força a JVM inteira a rodar em UTC (Coordinated Universal Time)
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

}
