package com.Ibrocold.DinerApp.entities;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name="USERS")
public class User {

    @Id
    @GeneratedValue
    private Long userId;

    @Column(unique = true,name = "display_name")
    private String name;

    @Column(name="city")
    private String city;

    @Column(name="state")
    private String state;

    @Column(name="zip_code")
    private String zipCode;

    @Column(name="peanut_allergies")
    private Boolean peanutInterested;

    @Column(name="egg_allergies")
    private Boolean eggInterested;

    @Column(name="dairy_allergies")
    private Boolean dairyInterested;

}
