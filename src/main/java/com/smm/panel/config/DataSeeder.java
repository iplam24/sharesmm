package com.smm.panel.config;

import com.smm.panel.entity.Role;
import com.smm.panel.entity.User;
import com.smm.panel.entity.Wallet;
import com.smm.panel.entity.UserRank;
import com.smm.panel.repository.RoleRepository;
import com.smm.panel.repository.UserRepository;
import com.smm.panel.repository.UserRankRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.UUID;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner initData(RoleRepository roleRepository,
                                      UserRepository userRepository,
                                      UserRankRepository userRankRepository,
                                      PasswordEncoder passwordEncoder) {
        return args -> {
            // Seed default ranks
            UserRank employeeRank = userRankRepository.findByName("Thành viên");
            if (employeeRank == null) {
                employeeRank = new UserRank();
                employeeRank.setName("Thành viên");
                employeeRank.setMinDeposit(BigDecimal.ZERO);
                employeeRank.setDiscountPercent(new BigDecimal("0.00")); // 2% discount for Employee
                userRankRepository.save(employeeRank);
            }

            // Seed roles
            Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseGet(() -> {
                Role role = new Role();
                role.setName("ROLE_ADMIN");
                return roleRepository.save(role);
            });

            Role userRole = roleRepository.findByName("ROLE_USER").orElseGet(() -> {
                Role role = new Role();
                role.setName("ROLE_USER");
                return roleRepository.save(role);
            });

            // Seed admin user
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("Lam14032004@"));
                admin.setApiKey(UUID.randomUUID().toString());
                admin.getRoles().add(adminRole);
                admin.getRoles().add(userRole);
                
                Wallet wallet = new Wallet();
                wallet.setBalance(new java.math.BigDecimal("10000.0")); // Give admin some default balance
                admin.setWallet(wallet);

                userRepository.save(admin);
                System.out.println("Default admin created: admin / Lam14032004@");
            }
        };
    }
}
