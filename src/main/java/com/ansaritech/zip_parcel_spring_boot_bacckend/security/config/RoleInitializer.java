package com.ansaritech.zip_parcel_spring_boot_bacckend.security.config;

import com.ansaritech.zip_parcel_spring_boot_bacckend.entity.Role;
import com.ansaritech.zip_parcel_spring_boot_bacckend.enums.AppRole;
import com.ansaritech.zip_parcel_spring_boot_bacckend.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RoleInitializer {

    @Bean
    CommandLineRunner createDefaultRoles(RoleRepository roleRepository) {
        return args -> {
            for (AppRole appRole : AppRole.values()) {
                String roleName = appRole.name();
                if (!roleRepository.existsById(roleName)) {
                    roleRepository.save(new Role(roleName));
                }
            }
        };
    }
}
