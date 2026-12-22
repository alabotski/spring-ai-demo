package by.spring.ai.auth.config;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.provisioning.JdbcUserDetailsManager;

@Configuration
public class JdbcConfig {

  @Bean
  JdbcUserDetailsManager jdbcUserDetailsManager(DataSource dataSource) {
    var dm = new JdbcUserDetailsManager(dataSource);
    dm.setEnableUpdatePassword(true);
    return dm;
  }
}
