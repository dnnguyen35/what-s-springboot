package com.example.abcxyz.configuration;

import com.example.abcxyz.entity.Role;
import com.example.abcxyz.enums.RoleName;
import com.example.abcxyz.repository.RoleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;

    public DataSeeder(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        createRoleIfNotExists(RoleName.ROLE_USER);
        createRoleIfNotExists(RoleName.ROLE_ADMIN);

        log.info("DataSeeder run successfully");
    }

    private void createRoleIfNotExists(RoleName roleName) {
        if (this.roleRepository.findByName(roleName).isEmpty()) {
            Role role = Role.builder()
                    .name(roleName)
                    .build();

            this.roleRepository.save(role);
        }
    }
}
