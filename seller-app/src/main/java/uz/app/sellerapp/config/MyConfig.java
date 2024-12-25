package uz.app.sellerapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import uz.app.sellerapp.repository.UserRepository;

@Configuration
public class MyConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        return http
                .csrf(c-> c.disable())
                .cors(c -> c.disable())
                .authorizeHttpRequests(authent->{
                    authent
                            .requestMatchers("/seller/**","/seller/swagger/**","/seller/swagger-ui/**","/v3/**")
                            .permitAll()
//                            .requestMatchers(HttpMethod.POST ,"/seller/**")
//                            .hasRole("SELLER")
                            .anyRequest()
                            .authenticated();
                })
                .build();
//        http
//                .authorizeRequests()
//                .antMatchers("/api/seller/**").hasRole("SELLER")
//                .anyRequest().authenticated()
//                .and()
//                .httpBasic()
//                .and()
//                .csrf().disable();
//        return http.build();
    }
//    @Bean
//    UserDetailsService userDetailsService(UserRepository userRepository){
//        UserDetailsService service =(username)->{
//            return userRepository.findByUsername(username).orElseThrow();
//        };
//        return service;
//    }
}
