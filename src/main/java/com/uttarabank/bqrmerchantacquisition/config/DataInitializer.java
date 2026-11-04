package com.uttarabank.bqrmerchantacquisition.config;

import com.uttarabank.bqrmerchantacquisition.authentication.repository.RoleRepository;
import com.uttarabank.bqrmerchantacquisition.authentication.repository.UserRepository;
import com.uttarabank.bqrmerchantacquisition.domain.role.Role;
import com.uttarabank.bqrmerchantacquisition.domain.user.User;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

//@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (roleRepository.count() == 0) {
            Role adminRole = Role.builder()
                    .name("ADMIN")
                    .description("Administrator Role")
                    .status(true)
                    .build();
            roleRepository.save(adminRole);

            if (userRepository.count() == 0) {
                User adminUser = User.builder()
                        .employeeId("admin")
                        .password(passwordEncoder.encode("123"))
                        .fullName("System Administrator")
                        .enabled(true)
                        .role(adminRole)
                        .build();
                userRepository.save(adminUser);
            }
        }
    }
}
