package com.gravityguild.currencyexchange.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Currency Exchange Rates API",
                version = "1.0.0",
                description = """
                        Currency Exchange Rates Provider Service API
                        
                        This API provides up-to-date exchange rates for supported currencies.
                        Exchange rates are updated hourly from multiple providers.
                        
                        ### Authentication
                        Most endpoints require JWT authentication. Obtain a token by logging in at `/api/v1/auth/login`.
                        
                        ### Test Users
                        - **admin/admin** - Full access (ROLE_ADMIN)
                        - **user/user** - Basic access (ROLE_USER)
                        - **premium/premium** - Premium access (ROLE_PREMIUM_USER)
                        """,
                contact = @Contact(
                        name = "Gravity Guild",
                        email = "support@gravityguild.com"
                )
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "Local server"),
                @Server(url = "http://localhost:8080", description = "Docker server")
        }
)
@SecurityScheme(
        name = "Bearer Authentication",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        scheme = "bearer"
)
public class OpenApiConfig {
}
