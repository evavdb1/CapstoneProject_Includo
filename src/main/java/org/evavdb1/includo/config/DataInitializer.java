package org.evavdb1.includo.config;

import org.evavdb1.includo.entities.School;
import org.evavdb1.includo.entities.User;
import org.evavdb1.includo.entities.UserRole;
import org.evavdb1.includo.repositories.SchoolRepository;
import org.evavdb1.includo.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Data Initializer
 * Runs on application startup to create default data:
 * - Default schools (School Zee, School Stad, School Dorp)
 * - Admin user
 * - Optional: Sample users for testing
 */

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private SchoolRepository schoolRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.init.create-sample-data:false}")
    private boolean createSampleData;

    @Value("${app.init.admin.username:admin}")
    private String adminUsername;

    @Value("${app.init.admin.password:admin123}")
    private String adminPassword;

    @Value("${app.init.admin.email:admin@includo.be}")
    private String adminEmail;

    @Override
    public void run(String... args) throws Exception {
        logger.info("*** Starting Data Initialization... ***");

        createAdminUser();

        if (createSampleData) {
            createSchools();
            createSampleUsers();
        }

        logger.info("*** Data Initialization complete ***");
    }

    /**
     * Create default schools
     * - School Zee
     * - School Stad
     * - School Dorp
     */
    private void createSchools() {
        logger.info("Creating default schools...");

        String[] schoolNames = {"School Zee", "School Stad", "School Dorp"};
        String[] addresses = {
                "Zeedijk 1, 8370 Blankenberge",
                "Markt 1, 8000 Brugge",
                "Dorpsstraat 1, 8020 Ruddervoorde"
        };
        String[] phones = {
                "050 12 34 56",
                "050 78 91 01",
                "050 11 21 31"
        };
        String[] emails = {
                "info@schoolzee.be",
                "info@schoolstad.be",
                "info@schooldorp.be"
        };

        int created = 0;
        int existing = 0;

        for (int i = 0; i < schoolNames.length; i++) {
            if (!schoolRepository.existsByName(schoolNames[i])) {
                School school = new School(schoolNames[i]);
                school.setAddress(addresses[i]);
                school.setPhone(phones[i]);
                school.setEmail(emails[i]);
                schoolRepository.save(school);
                logger.info("Created school: {}", schoolNames[i]);
                created++;
            } else {
                logger.info("- School already exists: {}", schoolNames[i]);
                existing++;
            }
        }

        logger.info("Schools: {} created, {} already existed", created, existing);
    }

    /**
     * Create admin user
     * Default credentials can be overridden in application.properties:
     * - app.init.admin.username (default: admin)
     * - app.init.admin.password (default: admin123)
     * - app.init.admin.email (default: eva@includo.be)
     */
    private void createAdminUser() {
        logger.info("Creating admin user...");

        if (userRepository.existsByUsername(adminUsername)) {
            logger.info("- Admin user already exists: {}", adminUsername);
            return;
        }

        String hashedPassword = passwordEncoder.encode(adminPassword);

        User admin = new User(
                adminUsername,
                adminEmail,
                hashedPassword,
                "Eva",
                "Administrator",
                UserRole.ADMIN
        );
        admin.setSchool(null);

        userRepository.save(admin);

        logger.info("  Created admin user");
        logger.info("  Username: {}", adminUsername);
        logger.info("  Password: {} ", adminPassword);
        logger.info("  Email: {}", adminEmail);
    }

    /**
     * Create sample users for testing
     * Only runs if app.init.create-sample-data=true in application.properties
     *
     * Creates one user per role to test all functionality
     */
    private void createSampleUsers() {
        logger.info("Creating sample users for testing...");

        School schoolZee = schoolRepository.findByName("School Zee").orElse(null);
        School schoolStad = schoolRepository.findByName("School Stad").orElse(null);

        if (schoolZee == null || schoolStad == null) {
            logger.warn("Cannot create sample users - schools not found");
            return;
        }

        int created = 0;

        if (!userRepository.existsByUsername("joni")) {
            User leerondersteuner = createUser(
                    "joni",
                    "joni@includo.be",
                    "Joni",
                    "Ondersteuner",
                    UserRole.LEERONDERSTEUNER,
                    null
            );
            userRepository.save(leerondersteuner);
            logger.info("Created LEERONDERSTEUNER: joni");
            created++;
        }

        if (!userRepository.existsByUsername("zlk01")) {
            User zorgleerkracht = createUser(
                    "zlk01",
                    "zlk01@schoolzee.be",
                    "Claire",
                    "Zorgleerkracht",
                    UserRole.ZORGLEERKRACHT,
                    schoolZee
            );
            userRepository.save(zorgleerkracht);
            logger.info("Created ZORGLEERKRACHT: zlk01 (School Zee)");
            created++;
        }

        if (!userRepository.existsByUsername("lk01")) {
            User leerkracht = createUser(
                    "lk01",
                    "lk01@schoolzee.be",
                    "Peter",
                    "Leerkracht",
                    UserRole.LEERKRACHT,
                    schoolZee
            );
            userRepository.save(leerkracht);
            logger.info("Created LEERKRACHT: lk01 (School Zee)");
            created++;
        }

        if (!userRepository.existsByUsername("dir01")) {
            User directeur = createUser(
                    "dir01",
                    "dir01@schoolzee.be",
                    "Vince",
                    "Directeur",
                    UserRole.DIRECTEUR,
                    schoolZee
            );
            userRepository.save(directeur);
            logger.info("Created DIRECTEUR: dir01 (School Zee)");
            created++;
        }

        if (!userRepository.existsByUsername("clb01")) {
            User clb = createUser(
                    "clb01",
                    "clb01@clb.be",
                    "Liezie",
                    "CLB",
                    UserRole.CLB,
                    null
            );
            userRepository.save(clb);
            logger.info("Created CLB: clb01");
            created++;
        }

        if (!userRepository.existsByUsername("schoolStad")) {
            User school = createUser(
                    "stad",
                    "contact@schoolstad.be",
                    "Stad",
                    "School Account",
                    UserRole.SCHOOL,
                    schoolStad
            );
            userRepository.save(school);
            logger.info("Created SCHOOL: schoolStad (School Stad)");
            created++;
        }

        if (!userRepository.existsByUsername("lk02")) {
            User leerkracht2 = createUser(
                    "lk02",
                    "lk02@schoolstad.be",
                    "Christel",
                    "Leerkracht",
                    UserRole.LEERKRACHT,
                    schoolStad
            );
            userRepository.save(leerkracht2);
            logger.info("Created LEERKRACHT: lk02 (School Stad)");
            created++;
        }

        if (!userRepository.existsByUsername("lo02")) {
            User leerondersteuner = createUser(
                    "lo02",
                    "lo02@includo.be",
                    "Dries",
                    "Ondersteuner",
                    UserRole.LEERONDERSTEUNER,
                    null
            );
            userRepository.save(leerondersteuner);
            logger.info("Created LEERONDERSTEUNER: lo02");
            created++;
        }

        logger.info("Sample users: {} created", created);
        logger.info("Default password for all sample users: password123");
    }

    /**
     * Helper method to create a user
     */
    private User createUser(String username, String email, String firstName,
                            String lastName, UserRole role, School school) {
        String hashedPassword = passwordEncoder.encode("password123");

        User user = new User(username, email, hashedPassword, firstName, lastName, role);
        user.setSchool(school);

        return user;
    }

    /**
     * Print summary of created data
     */
    private void printSummary() {
        long schoolCount = schoolRepository.count();
        long userCount = userRepository.count();

        logger.info("*** Database Summary: ***");
        logger.info("  Schools: {}", schoolCount);
        logger.info("  Users: {}", userCount);
    }
}