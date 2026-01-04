package lt.aurmam.tutorial.databases.config.db.auditdb;

import lombok.Getter;
import lombok.Setter;
import lt.aurmam.tutorial.databases.config.db.HikariCPConfig;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "spring.auditdb.datasource")
public class AuditDBDataSourceProperties extends DataSourceProperties {

    @NestedConfigurationProperty
    private HikariCPConfig hikari;
}