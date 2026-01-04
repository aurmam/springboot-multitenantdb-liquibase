package lt.aurmam.tutorial.databases.config.db;

import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;

import javax.sql.DataSource;

/**
 * Factory for creating and configuring DataSource instances.
 * Handles HikariCP configuration and reduces boilerplate in DatabaseConfigurer.
 */
@Slf4j
public class DataSourceFactory {

    public static DataSource create(String databaseName, DataSourceProperties props) {
        log.debug("Creating DataSource for '{}': {}", databaseName, props.getUrl());

        HikariDataSource dataSource = props.initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();

        applyHikariConfig(databaseName, dataSource, props);
        log.debug("DataSource created for '{}' with pool: {}", databaseName, dataSource.getPoolName());

        return dataSource;
    }

    private static void applyHikariConfig(String dbName, HikariDataSource dataSource, DataSourceProperties props) {
        try {
            HikariCPConfig hikari = getHikariConfig(props);
            if (hikari != null) {
                applyConfig(dataSource, hikari);
                log.info("Applied Hikari config for '{}': pool={}, max-size={}, min-idle={}",
                        dbName, dataSource.getPoolName(), dataSource.getMaximumPoolSize(),
                        dataSource.getMinimumIdle());
            }
        } catch (Exception e) {
            log.debug("No Hikari config for '{}', using defaults", dbName);
        }
    }

    private static HikariCPConfig getHikariConfig(DataSourceProperties props) throws Exception {
        var method = props.getClass().getMethod("getHikari");
        Object config = method.invoke(props);
        return config instanceof HikariCPConfig ? (HikariCPConfig) config : null;
    }

    private static void applyConfig(HikariDataSource ds, HikariCPConfig cfg) {
        if (cfg.getPoolName() != null) ds.setPoolName(cfg.getPoolName());
        if (cfg.getMaximumPoolSize() != null && cfg.getMaximumPoolSize() > 0) ds.setMaximumPoolSize(cfg.getMaximumPoolSize());
        if (cfg.getMinimumIdle() != null && cfg.getMinimumIdle() >= 0) ds.setMinimumIdle(cfg.getMinimumIdle());
        if (cfg.getIdleTimeout() != null && cfg.getIdleTimeout() > 0) ds.setIdleTimeout(cfg.getIdleTimeout());
        if (cfg.getMaxLifetime() != null && cfg.getMaxLifetime() > 0) ds.setMaxLifetime(cfg.getMaxLifetime());
        if (cfg.getConnectionTimeout() != null && cfg.getConnectionTimeout() > 0) ds.setConnectionTimeout(cfg.getConnectionTimeout());
        if (cfg.getValidationTimeout() != null && cfg.getValidationTimeout() > 0) ds.setValidationTimeout(cfg.getValidationTimeout());
        if (cfg.getLeakDetectionThreshold() != null && cfg.getLeakDetectionThreshold() > 0) ds.setLeakDetectionThreshold(cfg.getLeakDetectionThreshold());
        if (cfg.getAutoCommit() != null) ds.setAutoCommit(cfg.getAutoCommit());
        if (cfg.getConnectionTestQuery() != null) ds.setConnectionTestQuery(cfg.getConnectionTestQuery());
        if (cfg.getConnectionInitSql() != null) ds.setConnectionInitSql(cfg.getConnectionInitSql());
    }
}

