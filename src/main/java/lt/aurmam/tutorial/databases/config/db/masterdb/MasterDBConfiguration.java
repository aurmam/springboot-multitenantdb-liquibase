package lt.aurmam.tutorial.databases.config.db.masterdb;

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
        basePackages = "lt.aurmam.tutorial.databases.repository.master",
        entityManagerFactoryRef = "masterDBEntityManagerFactory",
        transactionManagerRef = "masterDBTransactionManager")
public class MasterDBConfiguration {

    @Bean
    public DatabaseConfigurer masterDBConfigurer(
            MasterDBDataSourceProperties dataSourceProps,
            MasterDBJpaProperties jpaProps,
            MasterDBLiquibaseProperties liquibaseProps,
            @Value("${spring.masterdb.packages-to-scan}") String[] packagesToScan,
            EntityManagerFactoryBuilder emfBuilder) {
        return new DatabaseConfigurer("masterdb", dataSourceProps, jpaProps, liquibaseProps, packagesToScan, emfBuilder);
    }

    @Bean
    public DataSource masterDBDataSource(@Qualifier("masterDBConfigurer") DatabaseConfigurer configurer) {
        return configurer.dataSource();
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean masterDBEntityManagerFactory(
            @Qualifier("masterDBDataSource") DataSource dataSource,
            @Qualifier("masterDBConfigurer") DatabaseConfigurer configurer) {
        return configurer.entityManagerFactory(dataSource);
    }

    @Bean
    public PlatformTransactionManager masterDBTransactionManager(
            @Qualifier("masterDBEntityManagerFactory") LocalContainerEntityManagerFactoryBean emf,
            @Qualifier("masterDBConfigurer") DatabaseConfigurer configurer) {
        return configurer.transactionManager(emf);
    }

    @Bean
    public DataSource masterDBLiquibaseDataSource(MasterDBLiquibaseDataSourceProperties liquibaseDataSourceProps) {
        return liquibaseDataSourceProps.initializeDataSourceBuilder().build();
    }

    @Bean
    public SpringLiquibase masterDBLiquibase(
            @Qualifier("masterDBLiquibaseDataSource") DataSource dataSource,
            @Qualifier("masterDBConfigurer") DatabaseConfigurer configurer) {
        return configurer.liquibase(dataSource);
    }
}