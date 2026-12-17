package ru.sirius.kii.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.provisioning.InMemoryUserDetailsManager
import org.springframework.security.web.SecurityFilterChain

/**
 * Конфигурация безопасности (Т-5, У-3, У-4).
 * Роли: DEVELOPER, KNOWLEDGE_ADMIN, SECURITY_ANALYST.
 * Для учебного стенда используются in-memory пользователи.
 * В продакшне: заменить на интеграцию с корпоративным IdP.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
class SecurityConfig {

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @Bean
    fun userDetailsService(encoder: PasswordEncoder): UserDetailsService {
        // Учебные тестовые пользователи — пароли передаются через переменные окружения
        val developer = User.builder()
            .username(System.getenv("DEV_USER") ?: "dev1")
            .password(encoder.encode(System.getenv("DEV_PASS") ?: "dev-pass-change-me"))
            .roles("DEVELOPER")
            .build()

        val admin = User.builder()
            .username(System.getenv("ADMIN_USER") ?: "admin1")
            .password(encoder.encode(System.getenv("ADMIN_PASS") ?: "admin-pass-change-me"))
            .roles("KNOWLEDGE_ADMIN")
            .build()

        val analyst = User.builder()
            .username(System.getenv("ANALYST_USER") ?: "analyst1")
            .password(encoder.encode(System.getenv("ANALYST_PASS") ?: "analyst-pass-change-me"))
            .roles("SECURITY_ANALYST")
            .build()

        return InMemoryUserDetailsManager(developer, admin, analyst)
    }

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .authorizeHttpRequests { auth ->
                auth
                    .requestMatchers("/actuator/health").permitAll()
                    .anyRequest().authenticated()
            }
            .httpBasic { }

        return http.build()
    }
}
