package lt.aurmam.tutorial.databases.config.db;

import org.springframework.boot.jpa.EntityManagerFactoryBuilder;
import org.springframework.boot.jpa.autoconfigure.JpaProperties;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;

import javax.sql.DataSource;

public class LocalContainerEntityManagerFactory {

    public static LocalContainerEntityManagerFactoryBean createLocalContainerEntityManagerFactoryBean(
            String [] packagesToScan,
            DataSource dataSource,
            JpaProperties jpaProperties,
            EntityManagerFactoryBuilder builder,
            String persistenceUnitName) {
        return builder
                .dataSource(dataSource)
                .packages(packagesToScan)
                .persistenceUnit(persistenceUnitName)
                .properties(jpaProperties.getProperties())
                .build();
    }
}

