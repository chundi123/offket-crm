package com.offket.crm;

import com.offket.crm.model.Role;
import com.offket.crm.model.User;
import com.offket.crm.repository.RoleRepository;
import com.offket.crm.repository.UserRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@SpringBootApplication
@EnableMethodSecurity(prePostEnabled = true)
@EnableJpaAuditing
@EnableScheduling
@EnableAsync // CRITICAL: Enable async processing for email/WhatsApp to prevent blocking
public class CrmApplication {

	private final RoleRepository roleRepository;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public CrmApplication(RoleRepository roleRepository, 
	                      UserRepository userRepository, 
	                      PasswordEncoder passwordEncoder) {
		this.roleRepository = roleRepository;
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public static void main(String[] args) {
		SpringApplication.run(CrmApplication.class, args);
	}
	
	@EventListener
	@Transactional
	public void onApplicationEvent(ContextRefreshedEvent event) {
		seedRoles();
		seedAdminUser();
	}
	
	@Transactional
	private void seedRoles() {
		List<String> roleNames = Arrays.asList("ADMIN", "SALE", "SUPPORT", "SUPER_ADMIN", "SALES");
		
		for (String roleName : roleNames) {
			if (!roleRepository.findByName(roleName).isPresent()) {
				Role role = new Role();
				role.setName(roleName);
				role.setCreatedAt(LocalDateTime.now());
				role.setUpdatedAt(LocalDateTime.now());
				roleRepository.save(role);
				System.out.println("✓ Created role: " + roleName);
			}
		}
	}
	
	@Transactional
	private void seedAdminUser() {
		// Check if admin user already exists
		Optional<User> existingAdminOpt = userRepository.findByEmail("admin@offket.com");
		
		if (existingAdminOpt.isPresent()) {
			// Admin exists - ensure it has ADMIN role
			User admin = existingAdminOpt.get();
			Optional<Role> adminRoleOpt = roleRepository.findByName("ADMIN");
			
			if (adminRoleOpt.isPresent()) {
				Set<Role> roles = admin.getRoles();
				if (roles == null) {
					roles = new HashSet<>();
				}
				
				// Check if ADMIN role is already assigned
				boolean hasAdminRole = roles.stream()
					.anyMatch(role -> "ADMIN".equals(role.getName()));
				
				if (!hasAdminRole) {
					roles.add(adminRoleOpt.get());
					admin.setRoles(roles);
					admin.setUpdatedAt(LocalDateTime.now());
					userRepository.save(admin);
					System.out.println("✓ Assigned ADMIN role to existing admin user");
				} else {
					System.out.println("✓ Admin user already has ADMIN role");
				}
			}
		} else {
			// Create new admin user
			User admin = new User();
			admin.setUsername("admin");
			admin.setEmail("admin@offket.com");
			admin.setPassword(passwordEncoder.encode("admin123"));
			admin.setActive(true);
			
			// Set audit fields manually since @CreatedDate might not work immediately
			LocalDateTime now = LocalDateTime.now();
			admin.setCreatedAt(now);
			admin.setUpdatedAt(now);
			
			// Assign ADMIN role
			Optional<Role> adminRoleOpt = roleRepository.findByName("ADMIN");
			if (adminRoleOpt.isPresent()) {
				Set<Role> roles = new HashSet<>();
				roles.add(adminRoleOpt.get());
				admin.setRoles(roles);
				
				userRepository.save(admin);
				System.out.println("✓ Created admin user with ADMIN role");
			} else {
				System.err.println("✗ ERROR: ADMIN role not found! Cannot create admin user.");
			}
		}
	}
}