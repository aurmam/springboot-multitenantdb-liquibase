package lt.aurmam.tutorial.databases.config.db.masterdb;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "spring.masterdb.liquibase.datasource")
public class MasterDBLiquibaseDataSourceProperties extends DataSourceProperties {
}

