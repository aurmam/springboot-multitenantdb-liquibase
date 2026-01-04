package lt.aurmam.tutorial.databases.config.db.auditdb;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jpa.autoconfigure.JpaProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "spring.auditdb.jpa")
public class AuditDBJpaProperties extends JpaProperties {}