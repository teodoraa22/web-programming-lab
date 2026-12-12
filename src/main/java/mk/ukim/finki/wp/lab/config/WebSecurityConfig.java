package mk.ukim.finki.wp.lab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails admin = User.withUsername("admin")
                .password(passwordEncoder.encode("admin"))
                .roles("ADMIN")
                .build();

        UserDetails ana = User.withUsername("ana.petrovska")
                .password(passwordEncoder.encode("ana123"))
                .roles("INSTRUCTOR")
                .build();

        UserDetails marko = User.withUsername("marko.trajkovski")
                .password(passwordEncoder.encode("marko123"))
                .roles("INSTRUCTOR")
                .build();

        UserDetails elena = User.withUsername("elena.stojanova")
                .password(passwordEncoder.encode("elena123"))
                .roles("INSTRUCTOR")
                .build();

        UserDetails user1 = User.withUsername("user1")
                .password(passwordEncoder.encode("user1"))
                .roles("USER")
                .build();

        UserDetails user2 = User.withUsername("user2")
                .password(passwordEncoder.encode("user2"))
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(admin, ana, marko, elena, user1, user2);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2/**", "/servlet/**"))
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
                .authorizeHttpRequests(auth -> auth
                        // 1. јавни страници
                        .requestMatchers("/", "/login", "/error", "/access-denied", "/css/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/workshops").permitAll()

                        // 2. форми и додавање
                        .requestMatchers("/workshops/workshop-form", "/workshops/add")
                        .hasAnyRole("ADMIN", "INSTRUCTOR")

                        // 3. уредување
                        .requestMatchers("/workshops/workshop-form/{id}", "/workshops/edit/{id}")
                        .hasAnyRole("ADMIN", "INSTRUCTOR")

                        // 4. бришење
                        .requestMatchers("/workshops/delete/{id}").hasRole("ADMIN")

                        // 5. учесник
                        .requestMatchers(HttpMethod.POST, "/registration").hasRole("USER")
                        .requestMatchers("/my-registrations/**").hasRole("USER")

                        // 6. инструктор
                        .requestMatchers("/my-workshops/**").hasRole("INSTRUCTOR")

                        // 7. администратор
                        .requestMatchers("/h2/**", "/servlet/**").hasRole("ADMIN")

                        // 8. сè останато
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .failureUrl("/login?error")
                        .successHandler((request, response, authentication) -> {
                            boolean isInstructor = authentication.getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_INSTRUCTOR"));
                            response.sendRedirect(isInstructor ? "/my-workshops" : "/workshops");
                        })
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"));

        return http.build();
    }
}