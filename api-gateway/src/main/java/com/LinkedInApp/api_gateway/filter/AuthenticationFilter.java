package com.LinkedInApp.api_gateway.filter;

import com.LinkedInApp.api_gateway.service.JWTService;
import io.jsonwebtoken.JwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

@Slf4j
@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    private final JWTService jwtService;

    public AuthenticationFilter(JWTService jwtService) {
        super(Config.class);
        this.jwtService=jwtService;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            log.info("Auth request: "+ exchange.getRequest().getURI());

            final String tokenHeader= exchange.getRequest().getHeaders().getFirst("Authorization");

            if(tokenHeader==null || !tokenHeader.startsWith("Bearer ")){
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete()   ;
            }

            final String token= tokenHeader.split("Bearer ")[1];

           try{
               final Long userId= jwtService.getUserIdFromToken(token);
               ServerWebExchange mutatedEchange= exchange.mutate()
                       .request(request-> request.header("X-user-Id", String.valueOf(userId)))
                       .build();

               return chain.filter(mutatedEchange);

           }

           catch(JwtException e){
               log.error("JWT Exception", e.getMessage());
               exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
               return exchange.getResponse().setComplete();
           }
        };
    }
    public static class Config{

    }
}
