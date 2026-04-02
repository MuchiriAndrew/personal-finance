package com.personalfinance.common.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FlywayConfig {

    @Bean(initMethod = "migrate")
    public Flyway flyway(DataSource dataSource) {
        return Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                .load();
    }

    @Bean
    public static BeanFactoryPostProcessor entityManagerFactoryDependsOnFlywayPostProcessor() {
        return beanFactory -> {
            if (beanFactory.containsBeanDefinition("entityManagerFactory")) {
                BeanDefinition entityManagerFactory = beanFactory.getBeanDefinition("entityManagerFactory");
                entityManagerFactory.setDependsOn(appendDependsOn(entityManagerFactory.getDependsOn(), "flyway"));
            }
        };
    }

    private static String[] appendDependsOn(String[] existing, String requiredDependency) {
        List<String> dependencies = new ArrayList<>();
        if (existing != null) {
            dependencies.addAll(Arrays.asList(existing));
        }
        if (!dependencies.contains(requiredDependency)) {
            dependencies.add(requiredDependency);
        }
        return dependencies.toArray(String[]::new);
    }
}
