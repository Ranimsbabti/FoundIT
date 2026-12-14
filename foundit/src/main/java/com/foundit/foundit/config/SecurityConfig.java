package com.foundit.foundit.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception //SecurityFilterChain lista mta3 des lois de securité yt3adew aleha el requests 9bal ma youslou lel code
    {
        http
                .csrf(csrf->csrf.disable()) //protection lel browser forms , 7atitou disabled bch najm testi bl postman
                .authorizeHttpRequests(auth->auth
                        .requestMatchers("/api/auth/**","/login","/error").permitAll() //permitAll() ta3ti access l nes lkol bch ya3mlou login
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated() //lbe9i lkol l user lezm ykoun logged bch yaccedilou
                )
                .formLogin(Customizer.withDefaults())
                .logout(Customizer.withDefaults());

        return http.build();
    }
}