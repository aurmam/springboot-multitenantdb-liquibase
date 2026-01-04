package lt.aurmam.tutorial.databases.config.db;

import liquibase.integration.spring.SpringLiquibase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.jpa.EntityManagerFactoryBuilder;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.boot.jpa.autoconfigure.JpaProperties;
import org.springframework.boot.liquibase.autoconfigure.LiquibaseProperties;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.Objects;

/**
 * Simplified configurer that delegates to specialized factories.
 * Each method focuses on a single responsibility.
 */
@Slf4j
public class DatabaseConfigurer {

    private final String databaseName;
    private final DataSourceProperties dataSourceProps;
    private final JpaProperties jpaProps;
    private final LiquibaseProperties liquibaseProps;
    private final String[] packagesToScan;
    private final EntityManagerFactoryBuilder emfBuilder;

    public DatabaseConfigurer(String databaseName,
                              DataSourceProperties dataSourceProps,
                              JpaProperties jpaProps,
                              LiquibaseProperties liquibaseProps,
                              String[] packagesToScan,
                              EntityManagerFactoryBuilder emfBuilder) {
        this.databaseName = databaseName;
        this.dataSourceProps = dataSourceProps;
        this.jpaProps = jpaProps;
        this.liquibaseProps = liquibaseProps;
        this.packagesToScan = packagesToScan;
        this.emfBuilder = emfBuilder;
    }

    public DataSource dataSource() {
        return DataSourceFactory.create(databaseName, dataSourceProps);
    }

    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
        return LocalContainerEntityManagerFactory.createLocalContainerEntityManagerFactoryBean(
                packagesToScan, dataSource, jpaProps, emfBuilder, databaseName);
    }

    public PlatformTransactionManager transactionManager(LocalContainerEntityManagerFactoryBean emf) {
        return new JpaTransactionManager(Objects.requireNonNull(emf.getObject()));
    }

    public SpringLiquibase liquibase(DataSource dataSource) {
        return SpringLiquibaseFactory.createSpringLiquibase(dataSource, liquibaseProps);
    }
}
