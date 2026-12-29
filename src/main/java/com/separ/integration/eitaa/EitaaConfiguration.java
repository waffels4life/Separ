package com.separ.integration.eitaa;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
@EnableConfigurationProperties(EitaaConfig.class)
public class EitaaConfiguration {

    @Bean
    public EitaaDataVerifier eitaaDataVerifier(EitaaConfig config) {
        return new EitaaDataVerifier(
                config.getAppToken(),
                config.getMaxAge(),
                Clock.systemUTC()
        );
    }
}
