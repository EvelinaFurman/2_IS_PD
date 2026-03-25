package lt.viko.eif.efurmanova.IS_2PD;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Is2PdApplication {

    public static void main(String[] args) {
        SpringApplication.run(Is2PdApplication.class, args);

        System.out.println("=================================");
        System.out.println("Program is running");
        System.out.println("Open browser at: http://localhost:8080");
        System.out.println("=================================");

    }

}
