package com.ansaritech.zip_parcel_spring_boot_bacckend.repository;

import com.ansaritech.zip_parcel_spring_boot_bacckend.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmail(String email);
    boolean existsByEmail(String email);
}
