package com.genie.hotel_genie_backend.user.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "Admin")
public class Admin extends User {
    private static final long serialVersionUID = 1L;
    // Additional fields specific to Admin, if any
    @Column(length = 20)
    private String phone;
}
