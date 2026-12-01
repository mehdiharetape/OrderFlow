package com.example.order_flow.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
public class MockGatewayDatabaseConfig {

    @Bean
    @ConfigurationProperties("mock-gateway.datasource")
    public DataSource mockGatewayDataSource(){
        return DataSourceBuilder.create().build();
    }

    @Bean
    public JdbcTemplate mockGatewayJdbcTemplate(
            @Qualifier("mockGatewayDataSource") DataSource ds)
    {
        return new JdbcTemplate(ds);
    }

    @Bean
    public PlatformTransactionManager mockGatewayTransactionalManager(
            @Qualifier("mockGatewayDataSource") DataSource ds)
    {
        return new DataSourceTransactionManager(ds);
    }
}
