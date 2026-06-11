package com.lensomni.gateway_service.route;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;
import static org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions.rewritePath;

@Configuration
public class GatewayRoutes {

    @Value("${services.auth-url:http://localhost:8084}")
    private String authUrl;

    @Value("${services.project-url:http://localhost:8082}")
    private String projectUrl;

    @Value("${services.media-url:http://localhost:8083}")
    private String mediaUrl;

    @Value("${services.profile-url:http://localhost:8085}")
    private String profileUrl;

    @Bean
    public RouterFunction<ServerResponse> authRoutes() {
        return GatewayRouterFunctions.route("auth-service")
                .route(RequestPredicates.path("/auth/**"), HandlerFunctions.http())
                .before(BeforeFilterFunctions.uri(authUrl))
                .filter(rewritePath("/auth/(?<segment>.*)", "/auth/${segment}"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> projectRoutes() {
        return GatewayRouterFunctions.route("project-service")
                .route(RequestPredicates.path("/content/**"), HandlerFunctions.http())
                .before(BeforeFilterFunctions.uri(projectUrl))
                .filter(rewritePath("/content/(?<segment>.*)", "/${segment}"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> mediaRoutes() {
        return GatewayRouterFunctions.route("media-service")
                .route(RequestPredicates.path("/media/**"), HandlerFunctions.http())
                .before(BeforeFilterFunctions.uri(mediaUrl))
                .filter(rewritePath("/media/(?<segment>.*)", "/media/${segment}"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> profileRoutes() {
        return GatewayRouterFunctions.route("profile-service")
                .route(RequestPredicates.path("/profiles/**"), HandlerFunctions.http())
                .before(BeforeFilterFunctions.uri(profileUrl))
                .filter(rewritePath("/profiles/(?<segment>.*)", "/profiles/${segment}"))
                .build();
    }
}