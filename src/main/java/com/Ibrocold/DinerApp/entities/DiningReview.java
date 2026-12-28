package com.Ibrocold.DinerApp.entities;


import jakarta.persistence.*;
import lombok.Data;


@Data
@Entity
public class DiningReview {

    @Id
    @GeneratedValue
    private Long Id;

    @Column
    private Long restaurantId;

    @Column
    private String displayName;

    @Column
    private Integer peanut;

    @Column
    private Integer egg;

    @Column
    private Integer dairy;

    @Column
    private String commentary;

    @Column
    @Enumerated(EnumType.STRING)
    private Status status;

}
