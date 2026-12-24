package com.transferflowapi.shared.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.net.URI;
import java.util.Arrays;
import java.util.Locale;
import java.util.Objects;

@Configuration(proxyBeanMethods = false)
public class CorsConfiguration implements WebMvcConfigurer {

    private static final String API_PATH = "/api/v1/**";

    private static final long MAX_AGE_SECONDS = 3600L;

    private final String[] allowedOrigins;

    public CorsConfiguration(
            @Value("${transferflow.cors.allowed-origins:http://localhost:4200}")
            String allowedOrigins
    ) {

        Objects.requireNonNull(
                allowedOrigins,
                "As origens CORS devem ser informadas."
        );

        this.allowedOrigins = Arrays.stream(
                        allowedOrigins.split(",", -1)
                )
                .map(String::trim)
                .map(CorsConfiguration::validateOrigin)
                .distinct()
                .toArray(String[]::new);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {

        registry.addMapping(API_PATH)
                .allowedOrigins(allowedOrigins)
                .allowedMethods(
                        "GET",
                        "POST",
                        "OPTIONS"
                )
                .allowedHeaders(
                        HttpHeaders.CONTENT_TYPE,
                        HttpHeaders.ACCEPT
                )
                .exposedHeaders(
                        HttpHeaders.LOCATION
                )
                .allowCredentials(false)
                .maxAge(MAX_AGE_SECONDS);
    }

    private static String validateOrigin(String origin) {

        if (origin.isBlank() || origin.contains("*")) {

            throw new IllegalArgumentException(
                    "Origem CORS vazia ou com wildcard não permitida."
            );
        }

        final URI uri;

        try {

            uri = URI.create(origin);

        } catch (IllegalArgumentException exception) {

            throw new IllegalArgumentException(
                    "Origem CORS com formato inválido.",
                    exception
            );
        }

        String scheme = uri.getScheme() == null
                ? ""
                : uri.getScheme().toLowerCase(Locale.ROOT);

        if (!"http".equals(scheme) && !"https".equals(scheme)) {

            throw new IllegalArgumentException(
                    "A origem CORS deve utilizar HTTP ou HTTPS."
            );
        }

        if (uri.getHost() == null
                || uri.getRawUserInfo() != null
                || uri.getRawQuery() != null
                || uri.getRawFragment() != null
                || !uri.getRawPath().isEmpty()
                || uri.getPort() > 65535
                || uri.getPort() == 0) {

            throw new IllegalArgumentException(
                    "A origem CORS deve conter apenas "
                            + "protocolo, host e porta opcional."
            );
        }

        return origin;
    }
}
