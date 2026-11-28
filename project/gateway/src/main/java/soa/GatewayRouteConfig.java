
package soa;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.rewritePath;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;

@Configuration
public class GatewayRouteConfig {

    // ================= AUTH SERVICE =================
    // POST /auth/login
    // GET  /auth/profile

    @Bean
    public RouterFunction<ServerResponse> authRoute() {
        return route("auth-service")
                .POST("/auth/login", http())
                .GET("/auth/profile", http())
                .before(uri("http://localhost:8004"))
                .build();
    }


    // ================= ORDERS SERVICE =================
    // GET  /gateway/ORDERSERVICE/orders
    // POST /gateway/ORDERSERVICE/orders

    @Bean
    public RouterFunction<ServerResponse> ordersRoute() {
        return route("orders-service")
                .GET("/gateway/ORDERSERVICE/orders", http())
                .POST("/gateway/ORDERSERVICE/orders", http())
                .before(rewritePath(
                        "/gateway/ORDERSERVICE/orders",
                        "/api/orders"
                ))
                .before(uri("http://localhost:8002"))
                .build();
    }


    // ================= RESTAURANT SERVICE =================
    // GET    /gateway/RESTAURANTSERVICE/restaurants
    // POST   /gateway/RESTAURANTSERVICE/restaurants
    // PUT    /gateway/RESTAURANTSERVICE/restaurants/{id}
    // DELETE /gateway/RESTAURANTSERVICE/restaurants/{id}

    @Bean
    public RouterFunction<ServerResponse> restaurantRoute() {
        return route("restaurant-service")
                .GET(
                        "/gateway/RESTAURANTSERVICE/restaurants",
                        http()
                )
                .POST(
                        "/gateway/RESTAURANTSERVICE/restaurants",
                        http()
                )
                .PUT(
                        "/gateway/RESTAURANTSERVICE/restaurants/{id}",
                        http()
                )
                .DELETE(
                        "/gateway/RESTAURANTSERVICE/restaurants/{id}",
                        http()
                )
                .before(rewritePath(
                        "/gateway/RESTAURANTSERVICE/restaurants(?<remaining>/.*)?",
                        "/api/restaurants${remaining}"
                ))
                .before(uri("http://localhost:8001"))
                .build();
    }
}