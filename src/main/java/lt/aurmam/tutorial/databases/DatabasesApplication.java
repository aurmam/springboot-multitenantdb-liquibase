package lt.aurmam.tutorial.databases;

import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@EnableSchedulerLock(defaultLockAtMostFor = "PT4M")
@SpringBootApplication(exclude = {
        DataSourceAutoConfiguration.class
})
public class DatabasesApplication {

    public static void main(String[] args) {
        SpringApplication.run(DatabasesApplication.class, args);
    }

}
