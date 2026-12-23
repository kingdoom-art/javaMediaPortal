package org.example.javamediaportal.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication(scanBasePackages = "org.example.javamediaportal")
@org.springframework.boot.persistence.autoconfigure.EntityScan("org.example.javamediaportal.entity")
@org.springframework.data.jpa.repository.config.EnableJpaRepositories("org.example.javamediaportal.repository")
@EnableMongoRepositories("org.example.javamediaportal.comment.repository")
public class JavaMediaPortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(JavaMediaPortalApplication.class, args);
    }

}
