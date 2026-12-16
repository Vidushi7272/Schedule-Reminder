package com.vidushi.schedulereminder.Config;

import com.vidushi.schedulereminder.Security.JwtAuthenticationFilter;
import com.vidushi.schedulereminder.Service.JWTService;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
//@Configuration- tells spring, this class contains configuration information. Inspect it for beans
public class SecurityConfig {
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
            JwtAuthenticationFilter filter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
        //returns an actual encoder object
    }
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JWTService jwtService) {
        return new JwtAuthenticationFilter(jwtService);
    }
    //Spring will:
    //1. Create the filter.
    //2. Inject JWTService into its constructor.
    //3. Manage the filter as a bean.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception{
        //http is configuration tool, injected by spring

        http.authorizeHttpRequests(auth->{
            auth.requestMatchers(HttpMethod.POST,"/auth/register").permitAll();
            auth.requestMatchers(HttpMethod.POST,"/auth/login").permitAll();
            auth.anyRequest().authenticated();
            // any other request must be authenticated
        });
        http.sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        //sessionManagement- opens session configuration
        http.csrf(csrf->csrf.disable());
        http.cors(Customizer.withDefaults());
        //Browsers enforce the same-origin policy by default.
        //CORS allows a server to explicitly permit requests from other origins.
        // Enables CORS in Spring Security and uses the rules defined in CorsConfig.
        // This allows our React frontend to make permitted requests without being
        // blocked by Spring Security, including preflight OPTIONS requests.
        http.addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
        );
        return http.build();
        // builds and returns configured filter chain
    }
}
