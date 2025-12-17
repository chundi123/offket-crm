package com.offket.crm;

import com.offket.crm.model.Role;
import com.offket.crm.model.User;
import com.offket.crm.repository.RoleRepository;
import com.offket.crm.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

	private static final Logger logger = LoggerFactory.getLogger(CrmApplication.class);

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
		// Only seed default admin if no admins exist at all (first time setup)
		// This prevents recreating deleted admins on restart
		if (userRepository.findAllAdmins().isEmpty()) {
			seedAdminUser();
		}
		seedSuperAdminUser();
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
				logger.info("Created role: {}", roleName);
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
					logger.info("Assigned ADMIN role to existing admin user");
				} else {
					logger.debug("Admin user already has ADMIN role");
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
				logger.info("Created admin user with ADMIN role");
			} else {
				System.err.println("✗ ERROR: ADMIN role not found! Cannot create admin user.");
			}
		}
	}
	
	@Transactional
	private void seedSuperAdminUser() {
		// Check if super admin user already exists by email
		Optional<User> existingSuperAdminOpt = userRepository.findByEmail("chandramohan4854@gmail.com");
		User superAdmin = null;
		
		// Also check by username
		if (!existingSuperAdminOpt.isPresent()) {
			existingSuperAdminOpt = userRepository.findAll().stream()
				.filter(u -> "ChandraMohan".equals(u.getUsername()))
				.findFirst();
		}
		
		if (existingSuperAdminOpt.isPresent()) {
			// Super admin exists - ensure it has SUPER_ADMIN role
			superAdmin = existingSuperAdminOpt.get();
			Optional<Role> superAdminRoleOpt = roleRepository.findByName("SUPER_ADMIN");
			
			if (superAdminRoleOpt.isPresent()) {
				Set<Role> roles = superAdmin.getRoles();
				if (roles == null) {
					roles = new HashSet<>();
				}
				
				// Check if SUPER_ADMIN role is already assigned
				boolean hasSuperAdminRole = roles.stream()
					.anyMatch(role -> "SUPER_ADMIN".equals(role.getName()));
				
				if (!hasSuperAdminRole) {
					// Remove other roles and assign only SUPER_ADMIN
					roles.clear();
					roles.add(superAdminRoleOpt.get());
					superAdmin.setRoles(roles);
					superAdmin.setUpdatedAt(LocalDateTime.now());
					// Update password and email
					superAdmin.setPassword(passwordEncoder.encode("ChandraMohanReddyOffket"));
					superAdmin.setEmail("chandramohan4854@gmail.com");
					userRepository.save(superAdmin);
					logger.info("Updated existing user to SUPER_ADMIN role");
				} else {
					// Update password and email in case they changed
					superAdmin.setPassword(passwordEncoder.encode("ChandraMohanReddyOffket"));
					superAdmin.setEmail("chandramohan4854@gmail.com");
					superAdmin.setUpdatedAt(LocalDateTime.now());
					userRepository.save(superAdmin);
					logger.info("Super admin user already exists with SUPER_ADMIN role (password and email updated)");
				}
			}
		} else {
			// Create new super admin user
			superAdmin = new User();
			superAdmin.setUsername("ChandraMohan");
			superAdmin.setEmail("chandramohan4854@gmail.com");
			superAdmin.setPassword(passwordEncoder.encode("ChandraMohanReddyOffket"));
			superAdmin.setActive(true);
			
			// Set audit fields manually since @CreatedDate might not work immediately
			LocalDateTime now = LocalDateTime.now();
			superAdmin.setCreatedAt(now);
			superAdmin.setUpdatedAt(now);
			
			// Assign SUPER_ADMIN role
			Optional<Role> superAdminRoleOpt = roleRepository.findByName("SUPER_ADMIN");
			if (superAdminRoleOpt.isPresent()) {
				Set<Role> roles = new HashSet<>();
				roles.add(superAdminRoleOpt.get());
				superAdmin.setRoles(roles);
				
				// Generate registration code for super admin
				String registrationCode = "ADMIN-" + String.format("%06d", System.currentTimeMillis() % 1000000) + "-" + 
						UUID.randomUUID().toString().substring(0, 8).toUpperCase();
				superAdmin.setRegistrationCode(registrationCode);
				
				userRepository.save(superAdmin);
				logger.info("Created super admin user with SUPER_ADMIN role - Username: ChandraMohan");
			} else {
				System.err.println("✗ ERROR: SUPER_ADMIN role not found! Cannot create super admin user.");
			}
		}
	}
}