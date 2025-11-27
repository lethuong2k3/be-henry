package com.victor_dev.henry.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Entity
@Table(name = "banner")
@Data
public class Blog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String title;

    @Column
    private String description;

    @Column
    private String imageUrl;

    @Column
    private Date createdAt;

    @Column
    private String createdBy;

    @Column
    private Date updatedAt;

    @Column
    private String updatedBy;

    @Column
    private boolean active;

    @Column
    private int status;
}
