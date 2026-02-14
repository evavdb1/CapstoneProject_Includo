package org.evavdb1.includo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class IncludoApplication {

    /**
     * Main entry point
     *
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        printBanner();

        SpringApplication.run(IncludoApplication.class, args);

        printStartupComplete();
    }

    /**
     * Additional CORS configuration (beyond SecurityConfig)
     * Allows global CORS for web MVC
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOriginPatterns(
                                "http://localhost:3000",
                                "http://localhost:4200",
                                "http://localhost:8080",
                                "http://localhost:5173"
                        )
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true)
                        .maxAge(3600);
            }
        };
    }

    /**
     * Print application banner
     */
    private static void printBanner() {
        System.out.println();
        System.out.println("  _____ _   _  _____ _      _    _ _____   ____  ");
        System.out.println(" |_   _| \\ | |/ ____| |    | |  | |  __ \\ / __ \\ ");
        System.out.println("   | | |  \\| | |    | |    | |  | | |  | | |  | |");
        System.out.println("   | | | . ` | |    | |    | |  | | |  | | |  | |");
        System.out.println("  _| |_| |\\  | |____| |____| |__| | |__| | |__| |");
        System.out.println(" |_____|_| \\_|\\_____|______|\\____/|_____/ \\____/ ");
        System.out.println();
        System.out.println("  IAC Tracking System");
        System.out.println("  Version 1.0.0");
        System.out.println();
    }

    /**
     * Print startup complete message
     */
    private static void printStartupComplete() {
        System.out.println();
        System.out.println("*** INCLUDO Application Started Successfully ***");
        System.out.println();
        System.out.println("Access the application:");
        System.out.println("  • API: http://localhost:8080/api");
        System.out.println("  • H2 Console: http://localhost:8080/h2-console");
        System.out.println();
        System.out.println("Default credentials:");
        System.out.println("  • Username: admin");
        System.out.println("  • Password: admin123");
        System.out.println();
        System.out.println("API Documentation:");
        System.out.println("  • Login: POST /api/auth/login");
        System.out.println("  • Children: GET /api/children");
        System.out.println("  • Goals: GET /api/goals");
        System.out.println();
        System.out.println("!! Remember to change default password in production");
        System.out.println();
    }
}