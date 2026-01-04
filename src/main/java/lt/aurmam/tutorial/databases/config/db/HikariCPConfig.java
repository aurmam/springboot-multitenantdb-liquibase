package lt.aurmam.tutorial.databases.config.db;

import lombok.Data;

@Data
public class HikariCPConfig {
    private String poolName;
    private Integer maximumPoolSize;
    private Integer minimumIdle;
    private Long idleTimeout;
    private Long maxLifetime;
    private Long connectionTimeout;
    private Long validationTimeout;
    private Long leakDetectionThreshold;
    private Boolean autoCommit;
    private String connectionTestQuery;
    private String connectionInitSql;
}

