package com.Ibrocold.DinerApp.controllers;

import com.Ibrocold.DinerApp.entities.DiningReview;
import com.Ibrocold.DinerApp.repositories.DiningReviewRepository;
import com.Ibrocold.DinerApp.services.DiningReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RestController
public class DiningReviewController {

    DiningReviewService diningReviewService;

    public DiningReviewController(DiningReviewService diningReviewService){
        this.diningReviewService = diningReviewService;
    }

    @GetMapping("/reviews/{id}")
    public DiningReview getReview(@PathVariable Long id){
        return this.diningReviewService.getReview(id);
    }

    @PostMapping("/reviews")
    public DiningReview createReview(@RequestBody DiningReview diningReview){
        return this.diningReviewService.createReview(diningReview);
    }
    @PutMapping("/reviews/{id}")
    public DiningReview updateReview(@RequestBody DiningReview diningReview, @PathVariable Long id){
        return this.diningReviewService.updateReview(diningReview,id);
    }
}
