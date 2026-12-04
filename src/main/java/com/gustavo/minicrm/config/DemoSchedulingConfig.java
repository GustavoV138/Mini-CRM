package com.gustavo.minicrm.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@Profile("demo")
@EnableScheduling
public class DemoSchedulingConfig {
}
