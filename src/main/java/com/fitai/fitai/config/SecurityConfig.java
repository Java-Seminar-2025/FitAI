package com.fitai.fitai.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

   @Bean
   public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
      http
              .csrf(csrf -> csrf.disable())
              .headers(h -> h.frameOptions(f -> f.sameOrigin()))
              .authorizeHttpRequests(auth -> auth
                      .requestMatchers(PathRequest.toH2Console()).permitAll()
                      .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                      .requestMatchers("/api/users/me").authenticated()
                      .requestMatchers("/login", "/register", "/css/**", "/js/**", "/images/**").permitAll()
                      .requestMatchers(HttpMethod.PUT, "/api/users/*").authenticated()
                      .requestMatchers(HttpMethod.DELETE, "/api/users/*").authenticated()
                      .requestMatchers("/onboarding").authenticated()
                      .requestMatchers(HttpMethod.POST, "/api/users/onboarding").authenticated()
                      .requestMatchers("/api/users", "/api/users/**").hasRole("ADMIN")
                      .anyRequest().authenticated())
              .exceptionHandling(e -> e
                      .defaultAuthenticationEntryPointFor(
                              new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                              request -> request.getRequestURI().startsWith("/api/"))
                      .authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/login")))
              .logout(l -> l
                      .logoutUrl("/api/auth/logout")
                      .logoutSuccessHandler((req, res, auth) -> res.setStatus(HttpServletResponse.SC_OK)));
      return http.build();
   }

   @Bean
   public PasswordEncoder passwordEncoder() {
      return new BCryptPasswordEncoder();
   }

   @Bean
   public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
      return config.getAuthenticationManager();
   }
}