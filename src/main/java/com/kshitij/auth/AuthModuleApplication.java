package com.kshitij.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Auth Module entry point.
 *
 * When used as a dependency in another project:
 * - Add @ComponentScan(basePackages = {"com.kshitij.auth", "com.yourpackage"})
 *   to your main application class, OR
 * - Add @Import(AuthModuleConfig.class)
 *
 * See README.md for full integration guide.
 */
@SpringBootApplication
@EnableScheduling
public class AuthModuleApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthModuleApplication.class, args);
    }
}
