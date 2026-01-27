package com.example.identityService.config;

import com.example.identityService.entity.Role;
import com.example.identityService.entity.User;
import com.example.identityService.repository.RoleRepository;
import com.example.identityService.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;

@Configuration
@Slf4j
public class ApplicationInitConfig {

    private final PasswordEncoder passwordEncoder;

    private final RoleRepository roleRepository;

    private static final String ADMIN_USER_NAME = "admin2";

    private static final String ADMIN_PASSWORD = "admin";

    public ApplicationInitConfig(PasswordEncoder passwordEncoder, RoleRepository roleRepository) {
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
    }

    @Bean
    ApplicationRunner applicationRunner(UserRepository userRepository){
        log.info("Initializing application.....");
        return args -> {
            if(userRepository.findByUserName(ADMIN_USER_NAME).isEmpty()){
                roleRepository.save(Role.builder()
                        .name("USER")
                        .description("User role")
                        .build());

//                Role adminRole =

                var roles = new HashSet<Role>();
                roles.add(roleRepository.save(Role.builder()
                        .name("ADMIN")
                        .description("Admin role")
                        .build()));

                User user = User.builder()
                        .userName(ADMIN_USER_NAME)
                        .password(passwordEncoder.encode(ADMIN_PASSWORD))
                        .role(roles)
                        .build();

                userRepository.save(user);
                log.info("admin user has been create with default password: admin");
            }

        };
    }
}
