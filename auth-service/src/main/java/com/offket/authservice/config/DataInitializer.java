package com.offket.authservice.config;

import com.offket.authservice.model.Permission;
import com.offket.authservice.model.Role;
import com.offket.authservice.repository.PermissionRepository;
import com.offket.authservice.repository.RoleRepository;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    @Override
    public void run(String... args) {
        if (permissionRepository.count() > 0) {
            log.info("Permissions already initialized; skipping DataInitializer.");
            return;
        }

        Map<String, String> permissions = Map.of(
                "USER_READ", "Read users",
                "USER_WRITE", "Create or update users",
                "USER_DELETE", "Delete users",
                "ROLE_READ", "Read roles",
                "ROLE_WRITE", "Create or update roles"
        );
        permissions.forEach((code, name) -> permissionRepository.findByCode(code)
                .or(() -> {
                    Permission p = Permission.builder()
                            .code(code)
                            .name(name)
                            .resource("AUTH")
                            .action(code)
                            .description(name)
                            .build();
                    return java.util.Optional.of(permissionRepository.save(p));
                }));

        createRoleIfMissing("ADMIN");
        createRoleIfMissing("USER");
        createRoleIfMissing("MANAGER");

        log.info("Auth service baseline roles and permissions ensured.");
    }

    private void createRoleIfMissing(String name) {
        roleRepository.findByName(name).orElseGet(() -> {
            Role role = Role.builder().name(name).build();
            return roleRepository.save(role);
        });
    }
}

