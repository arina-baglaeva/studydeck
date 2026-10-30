package com.studydeck.config;

import com.studydeck.repository.UserRepository;
import com.studydeck.service.LoginAttempts;
import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;

import java.time.Instant;

@Configuration(proxyBeanMethods = false)
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDetailsService userDetailsService(UserRepository users) {
        return email -> users.findByEmail(LoginAttempts.normalizeEmail(email))
                .map(user -> org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
                        .password(user.getPasswordHash())
                        .accountLocked(user.isLoginLocked(Instant.now()))
                        .roles("USER")
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
    }

    @Bean
    @Order(1)
    @Profile("dev")
    SecurityFilterChain h2ConsoleSecurity(HttpSecurity http) throws Exception {
        return http.securityMatcher(PathRequest.toH2Console())
                .authorizeHttpRequests(requests -> requests.anyRequest().permitAll())
                .csrf(csrf -> csrf.disable())
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .build();
    }

    @Bean
    SecurityFilterChain applicationSecurity(HttpSecurity http, LoginAttempts attempts) throws Exception {
        var successHandler = new SavedRequestAwareAuthenticationSuccessHandler();
        var failureHandler = new SimpleUrlAuthenticationFailureHandler("/login?error");
        return http.authorizeHttpRequests(requests -> requests
                        .requestMatchers("/login", "/register", "/css/**", "/js/**", "/error").permitAll()
                        .anyRequest().authenticated())
                .headers(headers -> headers
                        .frameOptions(frame -> frame.deny())
                        .contentSecurityPolicy(csp -> csp.policyDirectives(
                                "default-src 'self'; object-src 'none'; base-uri 'none'; "
                                        + "frame-ancestors 'none'; form-action 'self'")))
                .formLogin(login -> login.loginPage("/login").usernameParameter("email")
                        .successHandler((request, response, authentication) -> {
                            attempts.recordSuccess(authentication.getName());
                            successHandler.onAuthenticationSuccess(request, response, authentication);
                        })
                        .failureHandler((request, response, exception) -> {
                            String email = request.getParameter("email");
                            if (email != null && exception instanceof BadCredentialsException) {
                                attempts.recordFailure(email);
                            }
                            failureHandler.onAuthenticationFailure(request, response, exception);
                        }))
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .build();
    }
}
