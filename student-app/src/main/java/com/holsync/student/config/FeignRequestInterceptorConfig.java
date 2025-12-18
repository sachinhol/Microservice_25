package com.holsync.student.config;


import feign.RequestInterceptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

@Configuration
public class FeignRequestInterceptorConfig {

    Logger logger = LoggerFactory.getLogger(FeignRequestInterceptorConfig.class);

    @Bean
    public RequestInterceptor requestInterceptor(){
        return requestTemplate -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if(null != authentication && authentication instanceof JwtAuthenticationToken){
                JwtAuthenticationToken jwtToken = (JwtAuthenticationToken) authentication;

                String tokenValue= jwtToken.getToken().getTokenValue();

                requestTemplate.header("Authorization", "Bearer " + tokenValue);
            }


        };

    }
}
