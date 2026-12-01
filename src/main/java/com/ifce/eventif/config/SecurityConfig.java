package com.ifce.eventif.config;

import com.ifce.eventif.model.Perfil;
import com.ifce.eventif.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, AuthorizationManager<RequestAuthorizationContext> participanteAuthorizationManager) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/error", "/error/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/", "/eventos/**", "/cadastro", "/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/cadastro").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/organizador/**").hasRole("ORGANIZADOR")
                        .requestMatchers("/inscricoes/**", "/certificados/**", "/minhas-inscricoes").access(participanteAuthorizationManager)
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .passwordParameter("senha")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?erro")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .build();
    }

    @Bean
    public AuthorizationManager<RequestAuthorizationContext> participanteAuthorizationManager(UsuarioRepository usuarioRepository) {
        return (authentication, context) -> {
            String email = authentication.get().getName();
            boolean permitido = usuarioRepository.findByEmail(email)
                    .map(usuario -> usuario.temPerfil(Perfil.PARTICIPANTE)
                            && !usuario.temPerfil(Perfil.ORGANIZADOR)
                            && !usuario.temPerfil(Perfil.ADMIN))
                    .orElse(false);
            return new AuthorizationDecision(permitido);
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}