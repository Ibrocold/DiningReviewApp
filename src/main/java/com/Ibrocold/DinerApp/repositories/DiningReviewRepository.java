package com.Ibrocold.DinerApp.repositories;

import com.Ibrocold.DinerApp.entities.DiningReview;
import com.Ibrocold.DinerApp.entities.Status;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiningReviewRepository extends JpaRepository<DiningReview,Long>{


    List<DiningReview> findByStatus(Status status);
    List<DiningReview> findByStatusAndRestaurantId(Status status, Long Id);
}
