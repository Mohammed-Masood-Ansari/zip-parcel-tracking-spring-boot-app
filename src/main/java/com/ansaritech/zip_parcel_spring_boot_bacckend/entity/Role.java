package com.ansaritech.zip_parcel_spring_boot_bacckend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@Table(name = "roles")
public class Role {
    @Id
    @Column(name = "name", nullable = false, length = 32)
    private String name;

    public Role(String name) {
        this.name = name;
    }

}
