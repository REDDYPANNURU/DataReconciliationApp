package com.reconciliation.config;
import com.reconciliation.repository.UserRepository;
import com.reconciliation.service.AuthService;
import java.util.Locale;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean UserDetailsService userDetailsService(UserRepository users) {
        return name -> users.findByUsername(name.strip().toLowerCase(Locale.ROOT))
            .map(u -> User.withUsername(u.username).password(u.passwordHash).roles("USER").build())
            .orElseThrow(() -> new UsernameNotFoundException("Unknown user"));
    }

    @Bean SecurityFilterChain chain(HttpSecurity http, org.springframework.beans.factory.ObjectProvider<AuthService> auth) throws Exception {
        http.authorizeHttpRequests(a -> a
                .requestMatchers("/login.html", "/register.html", "/auth.js", "/api/auth/register", "/error").permitAll()
                .anyRequest().authenticated())
            .csrf(c -> c.spa())
            .formLogin(f -> f.loginPage("/login.html").loginProcessingUrl("/login")
                .successHandler((req, res, who) -> {
                    auth.getObject().log(who.getName(), "LOGIN");
                    res.setStatus(204);
                })
                .failureHandler((req, res, e) -> res.setStatus(401))
                .permitAll())
            .logout(l -> l.logoutSuccessHandler((req, res, who) -> res.setStatus(204)));
        return http.build();
    }
}
