package damianfryc.dailycat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class DailyCatApplication {

    public static void main(String[] args) {
        SpringApplication.run(DailyCatApplication.class, args);
    }
}
