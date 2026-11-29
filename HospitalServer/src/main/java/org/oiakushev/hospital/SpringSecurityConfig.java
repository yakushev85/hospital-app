package org.oiakushev.hospital;

import org.oiakushev.hospital.model.Personal;
import org.oiakushev.hospital.model.PersonalRole;
import org.oiakushev.hospital.repository.PersonalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HttpBasicConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SpringSecurityConfig {
    @Autowired
    private PersonalRepository personalRepository;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/status", "/docs/**", "/swagger-ui/**", "/login").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/**").authenticated()

                        .requestMatchers(HttpMethod.POST,
                                "/api/blood/**",
                                "/api/medical_tests/**",
                                "/api/patients/**",
                                "/api/pressure/**",
                                "/api/vaccinations/**")
                        .hasAnyRole(
                                PersonalRole.Nurse.getTitle(),
                                PersonalRole.Doctor.getTitle(),
                                PersonalRole.Admin.getTitle())

                        .requestMatchers(HttpMethod.PUT,
                                "/api/blood/**",
                                "/api/medical_tests/**",
                                "/api/patients/**",
                                "/api/pressure/**",
                                "/api/vaccinations/**")
                        .hasAnyRole(
                                PersonalRole.Nurse.getTitle(),
                                PersonalRole.Doctor.getTitle(),
                                PersonalRole.Admin.getTitle())

                        .requestMatchers(HttpMethod.POST, "/api/examinations/**")
                        .hasAnyRole(PersonalRole.Doctor.getTitle(), PersonalRole.Admin.getTitle())

                        .requestMatchers(HttpMethod.POST, "/api/personal/**")
                        .hasRole(PersonalRole.Admin.getTitle())

                        .requestMatchers(HttpMethod.PUT, "/api/personal/**")
                        .hasRole(PersonalRole.Admin.getTitle())
                )
                .httpBasic((Customizer<HttpBasicConfigurer<HttpSecurity>>) httpSecurityHttpBasicConfigurer -> {
                })
                .csrf(AbstractHttpConfigurer::disable);

        return http.build();
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            Personal personal = personalRepository.findByUsername(username);
            return User
                    .withUsername(personal.getUsername())
                    .password(personal.getPassword())
                    .roles(PersonalRole.fromIndex(personal.getRole()).getTitle())
                    .build();
        };
    }

}
