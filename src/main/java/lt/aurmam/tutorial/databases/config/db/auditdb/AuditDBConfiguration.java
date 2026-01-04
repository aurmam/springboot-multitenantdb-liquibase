package lt.aurmam.tutorial.databases.config.db.auditdb;

import liquibase.integration.spring.SpringLiquibase;
import lt.aurmam.tutorial.databases.config.db.DatabaseConfigurer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
@EnableJpaRepositories(
        basePackages = "lt.aurmam.tutorial.databases.repository.audit",
        entityManagerFactoryRef = "auditDBEntityManagerFactory",
        transactionManagerRef = "auditDBTransactionManager")
public class AuditDBConfiguration {

    @Bean
    public DatabaseConfigurer auditDBConfigurer(
            AuditDBDataSourceProperties dataSourceProps,
            AuditDBJpaProperties jpaProps,
            AuditDBLiquibaseProperties liquibaseProps,
            @Value("${spring.auditdb.packages-to-scan}") String[] packagesToScan,
            EntityManagerFactoryBuilder emfBuilder) {
        return new DatabaseConfigurer("auditdb", dataSourceProps, jpaProps, liquibaseProps, packagesToScan, emfBuilder);
    }

    @Bean
    public DataSource auditDBDataSource(@Qualifier("auditDBConfigurer") DatabaseConfigurer configurer) {
        return configurer.dataSource();
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean auditDBEntityManagerFactory(
            @Qualifier("auditDBDataSource") DataSource dataSource,
            @Qualifier("auditDBConfigurer") DatabaseConfigurer configurer) {
        return configurer.entityManagerFactory(dataSource);
    }

    @Bean
    public PlatformTransactionManager auditDBTransactionManager(
            @Qualifier("auditDBEntityManagerFactory") LocalContainerEntityManagerFactoryBean emf,
            @Qualifier("auditDBConfigurer") DatabaseConfigurer configurer) {
        return configurer.transactionManager(emf);
    }

    @Bean
    public DataSource auditDBLiquibaseDataSource(AuditDBLiquibaseDataSourceProperties liquibaseDataSourceProps) {
        return liquibaseDataSourceProps.initializeDataSourceBuilder().build();
    }

    @Bean
    public SpringLiquibase auditDBLiquibase(
            @Qualifier("auditDBLiquibaseDataSource") DataSource dataSource,
            @Qualifier("auditDBConfigurer") DatabaseConfigurer configurer) {
        return configurer.liquibase(dataSource);
    }
}