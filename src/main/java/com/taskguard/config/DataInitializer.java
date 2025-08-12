package com.taskguard.config;

import com.taskguard.entity.Role;
import com.taskguard.entity.User;
import com.taskguard.repository.RoleRepository;
import com.taskguard.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

// @Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        try {
            System.out.println("Starting data initialization...");
            
            // Create default roles first
            createDefaultRoles();
            
            // Wait a moment for roles to be committed
            Thread.sleep(100);
            
            // Create default admin user
            createDefaultAdminUser();
            
            System.out.println("Data initialization completed successfully!");
        } catch (Exception e) {
            System.err.println("Error during data initialization: " + e.getMessage());
            e.printStackTrace();
            // Don't fail the application startup
        }
    }

    @Transactional
    private void createDefaultRoles() {
        System.out.println("Creating default roles...");
        
        String[] roleNames = {"ADMIN", "USER", "MANAGER"};
        
        for (String roleName : roleNames) {
            if (!roleRepository.existsByName(roleName)) {
                Role role = new Role();
                role.setName(roleName);
                role.setDescription("Default " + roleName + " role");
                roleRepository.save(role);
                System.out.println("Created role: " + roleName);
            } else {
                System.out.println("Role already exists: " + roleName);
            }
        }
    }

    @Transactional
    private void createDefaultAdminUser() {
        System.out.println("Creating default admin user...");
        
        if (!userRepository.existsByUsername("admin")) {
            try {
                User adminUser = new User();
                adminUser.setUsername("admin");
                adminUser.setEmail("admin@taskguard.com");
                adminUser.setPassword(passwordEncoder.encode("admin123"));
                adminUser.setFirstName("Admin");
                adminUser.setLastName("User");
                adminUser.setIsActive(true);
                
                // Assign ADMIN role
                Role adminRole = roleRepository.findByName("ADMIN")
                        .orElseThrow(() -> new RuntimeException("ADMIN role not found"));
                
                adminUser.setRoles(new HashSet<>(Arrays.asList(adminRole)));
                
                userRepository.save(adminUser);
                System.out.println("Created admin user: admin");
            } catch (Exception e) {
                System.err.println("Error creating admin user: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.out.println("Admin user already exists");
        }
    }
}
