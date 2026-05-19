package damianfryc.chaoschess.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class ChaosChessApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChaosChessApplication.class, args);
    }
}
