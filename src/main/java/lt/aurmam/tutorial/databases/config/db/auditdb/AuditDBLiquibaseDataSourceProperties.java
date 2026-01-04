package lt.aurmam.tutorial.databases.config.db.auditdb;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "spring.auditdb.liquibase.datasource")
public class AuditDBLiquibaseDataSourceProperties extends DataSourceProperties {}