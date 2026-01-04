package lt.aurmam.tutorial.databases.config.db.masterdb;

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
@ConfigurationProperties(prefix = "spring.masterdb.datasource")
public class MasterDBDataSourceProperties extends DataSourceProperties {

    @NestedConfigurationProperty
    private HikariCPConfig hikari;

}

