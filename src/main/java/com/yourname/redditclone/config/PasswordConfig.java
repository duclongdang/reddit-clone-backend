package com.yourname.redditclone.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Tách riêng khỏi SecurityConfig để tránh vòng phụ thuộc: AuthService -> PasswordEncoder ->
 * SecurityConfig -> OAuth2AuthenticationSuccessHandler -> AuthService.
 */
@Configuration
public class PasswordConfig {

  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }
}
