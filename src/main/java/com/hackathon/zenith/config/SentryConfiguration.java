package com.hackathon.zenith.config;

import io.sentry.Sentry;
import io.sentry.SentryOptions;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
public class SentryConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(SentryConfiguration.class);

    @Value("${sentry.dsn}")
    private String sentryDsn;

    @PostConstruct
    public void init() {
        logger.info("Initializing Sentry manually with DSN from property...");
        Sentry.init(options -> {
            options.setDsn(sentryDsn);
            options.setEnableExternalConfiguration(true);
            options.setDebug(true);
            options.setTracesSampleRate(1.0);
            options.setAttachStacktrace(true);
        });
    }
}
