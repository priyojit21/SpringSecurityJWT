package com.springSecurity.SpringSecurity.security;

import com.springSecurity.SpringSecurity.jwt.AuthEntryPointJwt;
import com.springSecurity.SpringSecurity.jwt.AuthTokenFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.sql.DataSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    //spring boot automatically create a datasource for us
    @Autowired
    DataSource dataSource;

    @Autowired
    private AuthEntryPointJwt unauthorizedHandler;

    @Bean
    public AuthTokenFilter authenticationJwtTokenFilter() {
        return new AuthTokenFilter();
    }

    @Bean
//    This method creates a Security Filter Chain — a list of rules for protecting your app.
//    HttpSecurity http: It's like a security rulebook you're customizing.
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests((authorizeRequests) ->
                //only h2 console page a kono authentication chaibena
                authorizeRequests.requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/api/v1/student/signin").permitAll()
                        .anyRequest().authenticated());
//        makes our requests stateless, we will not have cookies now
        http.sessionManagement(session
                -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        http.exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler));
//        http.formLogin(Customizer.withDefaults());
//        http.httpBasic(Customizer.withDefaults());

        http.headers(headers ->
                headers.frameOptions(frameOptons -> frameOptons.sameOrigin()));
        http.csrf(csrf-> csrf.disable());

        //adding custom filter
        http.addFilterBefore(authenticationJwtTokenFilter(),
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }


    @Bean
    public UserDetailsService userDetailsService(DataSource dataSource) {
        return new JdbcUserDetailsManager(dataSource);
    }

    @Bean
    public CommandLineRunner initData(UserDetailsService userDetailsService){return args -> {
            JdbcUserDetailsManager manager = (JdbcUserDetailsManager) userDetailsService;
            UserDetails user1 = User.withUsername("user1")
                    //encode the pass word and save in db
                    .password(passwordEncoder().encode("password1"))
                    //noop , helps pw to save as plain text
//                .password("{noop}password1")
                    .roles("USER")
                    //this will give object of userDetails type
                    .build();

            UserDetails admin = User.withUsername("admin")
                    .password(passwordEncoder().encode("password1"))
//                .password("{noop}password1")
                    .roles("ADMIN")
                    .build();

            //creates and managers users in DB
            //inmemory userdetails manager replaced by jdbc userdetails manager
            JdbcUserDetailsManager userDetailsManager = new JdbcUserDetailsManager(dataSource);

            userDetailsManager.createUser(user1);
            userDetailsManager.createUser(admin);
//            return userDetailsManager;
        };
    }

    //password Encoder for hashing pw

    @Bean
    public PasswordEncoder passwordEncoder() {
        //using inbuilt bcrypt algoritm to encode
        return  new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration builder) throws Exception{
    return builder.getAuthenticationManager();
    }

}


//summary of code
//Turns on Spring Security.
//
//Disables CSRF.
//
//Makes sure every request needs login.
//
//Uses basic username/password authentication.