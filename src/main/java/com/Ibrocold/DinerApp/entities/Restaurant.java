package com.Ibrocold.DinerApp.entities;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Entity
@Data
@Component
@Table(name="RESTAURANT")
public class Restaurant {

    @Id
    @GeneratedValue
    @Column(name="restaurant_id")
    private Long RestaurantId;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Column(name = "peanut_score")
    private Double peanutScore;

    @Column(name = "name")
    private String name;


    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Column(name = "zip_code")
    private String zipCode;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Column(name = "egg_score")
    private Double eggScore;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Column(name = "dairy_score")
    private Double dairyScore;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Column(name = "average_overall_score")
    private Double averageOverallScore;

}
