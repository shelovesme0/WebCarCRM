package ua.kpi.webcarcrm;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Entry point of the WebCarCRM backend.
 *
 * <p>The application is a modular monolith: every domain (user, catalog, sales,
 * testdrive, servicing, statistics) lives in its own sub-package and talks to
 * other modules only through their public service interfaces.</p>
 *
 * <p>The default in-memory user store is excluded: users live in the database
 * and authenticate with JWT (see the {@code security} module).</p>
 *
 * <p>All dates are stored as local time of the dealership. The JVM time zone is
 * pinned to {@code APP_TIMEZONE} (default {@code Europe/Kyiv}) so that Java,
 * the database session and test-drive slots (09:00-18:00) agree regardless of
 * the server's own time zone.</p>
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@ConfigurationPropertiesScan
public class WebCarCrmApplication {

    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone(System.getenv().getOrDefault("APP_TIMEZONE", "Europe/Kyiv")));
        SpringApplication.run(WebCarCrmApplication.class, args);
    }
}
