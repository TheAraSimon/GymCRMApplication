package com.example.gymyou.config;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.orm.jpa.*;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = "com.example.gymyou.repository")
@PropertySource("classpath:application.properties")
@ComponentScan(basePackages = {
        "com.example.gymyou.service",
        "com.example.gymyou.logging",
        "com.example.gymyou.exception",
        "com.example.gymyou.model"
})
@RequiredArgsConstructor
public class JpaConfig {

    private final DataSource dataSource;

    @Value("${app.db.init.enabled:true}")
    private boolean dbInitEnabled;

    @PostConstruct
    public void initDatabase() {
        if (!dbInitEnabled) {
            System.out.println("DB initialization disabled");
            return;
        }

        System.out.println("Executing schema.sql and data.sql ...");

        ResourceDatabasePopulator resourceDatabasePopulator = new ResourceDatabasePopulator();
        resourceDatabasePopulator.addScript(new ClassPathResource("schema.sql"));
        resourceDatabasePopulator.addScript(new ClassPathResource("data.sql"));
        resourceDatabasePopulator.setSeparator(";");
        resourceDatabasePopulator.setContinueOnError(false);

        resourceDatabasePopulator.execute(dataSource);
    }


    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(
            DataSource dataSource,
            @Value("${hibernate.hbm2ddl.auto}") String ddlAuto,
            @Value("${app.db.init.enabled}") boolean dbInitEnabled) {
        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();

        Properties jpaProperties = new Properties();
        jpaProperties.setProperty("hibernate.format_sql", "false");

        if (dbInitEnabled) {
            jpaProperties.setProperty("hibernate.hbm2ddl.import_files", "data.sql");
        }
        LocalContainerEntityManagerFactoryBean entityManagerFactoryBean =
                new LocalContainerEntityManagerFactoryBean();
        entityManagerFactoryBean.setDataSource(dataSource);
        entityManagerFactoryBean.setPackagesToScan("com.example.gymyou.entity");
        entityManagerFactoryBean.setJpaVendorAdapter(vendorAdapter);
        entityManagerFactoryBean.setJpaProperties(jpaProperties);
        return entityManagerFactoryBean;
    }

    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory entityManagerFactoryBean) {
        return new JpaTransactionManager(entityManagerFactoryBean);
    }
}
