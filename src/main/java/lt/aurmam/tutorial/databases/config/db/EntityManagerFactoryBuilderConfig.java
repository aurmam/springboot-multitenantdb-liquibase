package lt.aurmam.tutorial.databases.config.db;

import org.springframework.boot.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

import java.util.HashMap;

@Configuration
public class EntityManagerFactoryBuilderConfig {

    @Bean
    public EntityManagerFactoryBuilder entityManagerFactoryBuilder() {

        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        vendorAdapter.setGenerateDdl(false);    // We use Liquibase for schema management
        vendorAdapter.setShowSql(false);        // Can be overridden per database via JPA properties
        return new EntityManagerFactoryBuilder(vendorAdapter, dataSource -> new HashMap<>(), null);
    }
}

