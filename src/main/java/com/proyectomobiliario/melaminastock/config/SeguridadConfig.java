package com.proyectomobiliario.melaminastock.config;

import jakarta.servlet.DispatcherType;
import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;

@Configuration
public class SeguridadConfig {

    @Bean
    JdbcUserDetailsManager usuarios(DataSource dataSource) {
        return new JdbcUserDetailsManager(dataSource);
    }

    @Bean
    BCryptPasswordEncoder codificador() {
        return new BCryptPasswordEncoder();
    }

    /** Permite invalidar las sesiones de una cuenta al modificarla. */
    @Bean
    SessionRegistry sesiones() {
        return new SessionRegistryImpl();
    }

    @Bean
    HttpSessionEventPublisher eventosSesion() {
        return new HttpSessionEventPublisher();
    }

    /** Spring Security aplica la primera regla que coincide con la ruta. */
    @Bean
    SecurityFilterChain permisos(HttpSecurity http, SessionRegistry sesiones) throws Exception {
        http.authorizeHttpRequests(reglas -> reglas
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/usuarios", "/usuarios/**", "/reportes").hasRole("ADMIN")
                .requestMatchers("/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/css/almacen.css").permitAll()
                .requestMatchers(HttpMethod.GET, "/inicio", "/materiales", "/materiales/").authenticated()
                .requestMatchers("/mermas", "/mermas/**").hasAnyRole("ADMIN", "TALLER")
                .requestMatchers("/", "/materiales/**", "/movimientos", "/movimientos/**", "/alertas", "/alertas/**",
                        "/ordenes", "/ordenes/**")
                    .hasAnyRole("ADMIN", "ALMACEN")
                .anyRequest().denyAll())
            .sessionManagement(s -> s.maximumSessions(-1).sessionRegistry(sesiones).expiredUrl("/login"))
            .formLogin(login -> login.loginPage("/login").defaultSuccessUrl("/inicio", true).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?salida").permitAll());
        return http.build();
    }
}
