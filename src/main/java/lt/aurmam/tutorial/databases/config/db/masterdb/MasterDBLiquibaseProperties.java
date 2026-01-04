package lt.aurmam.tutorial.databases.config.db.masterdb;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.liquibase.autoconfigure.LiquibaseProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "spring.masterdb.liquibase")
public class MasterDBLiquibaseProperties extends LiquibaseProperties {
}

