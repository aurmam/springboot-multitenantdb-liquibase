package lt.aurmam.tutorial.databases.config.db.auditdb;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.liquibase.autoconfigure.LiquibaseProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "spring.auditdb.liquibase")
public class AuditDBLiquibaseProperties extends LiquibaseProperties {}