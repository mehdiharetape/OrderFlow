package com.example.order_flow.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jdbc.repository.config.AbstractJdbcConfiguration;
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
@EnableJdbcRepositories(
        basePackages = "com.example.order_flow.repository.orderflow",
        jdbcOperationsRef = "orderFlowJdbcOperations",
        transactionManagerRef = "orderFlowTransactionManager"
)
public class OrderFlowDatabaseConfig extends AbstractJdbcConfiguration {

    @Primary
    @Bean
    @ConfigurationProperties("spring.datasource")
    public DataSource orderFlowDataSource(){
        return DataSourceBuilder.create().build();
    }

    @Primary
    @Bean
    public NamedParameterJdbcOperations orderFlowJdbcOperations(
            @Qualifier("orderFlowDataSource") DataSource ds)
    {
        return new NamedParameterJdbcTemplate(ds);
    }

    @Primary
    @Bean
    public PlatformTransactionManager orderFlowTransactionManager(
            @Qualifier("orderFlowDataSource") DataSource ds)
    {
        return new DataSourceTransactionManager(ds);
    }
}
