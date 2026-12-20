
package ldap_practice;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.ldap.EmbeddedLdapServerContextSourceFactoryBean;
import org.springframework.security.config.ldap.LdapBindAuthenticationManagerFactory;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.ldap.core.support.BaseLdapPathContextSource;

@Configuration
public class LdapConfig {

    @Bean
    EmbeddedLdapServerContextSourceFactoryBean contextSourceFactoryBean() {

        var factoryBean =
                EmbeddedLdapServerContextSourceFactoryBean.fromEmbeddedLdapServer();

        factoryBean.setPort(0);
        factoryBean.setRoot("dc=springframework,dc=org");
        factoryBean.setLdif("classpath:users.ldif");

        return factoryBean;
    }

    @Bean
    AuthenticationManager authenticationManager(
            BaseLdapPathContextSource contextSource) {

        var factory =
                new LdapBindAuthenticationManagerFactory(contextSource);

        factory.setUserDnPatterns("uid={0},ou=people");

        return factory.createAuthenticationManager();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        return http
                .authorizeHttpRequests(auth ->
                        auth.anyRequest().authenticated()
                )
                .formLogin(Customizer.withDefaults())
                .build();
    }
}
