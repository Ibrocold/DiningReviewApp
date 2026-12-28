package com.Ibrocold.DinerApp.controllers;

import com.Ibrocold.DinerApp.entities.AdminReview;
import com.Ibrocold.DinerApp.entities.DiningReview;
import com.Ibrocold.DinerApp.services.DiningReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminController {
    DiningReviewService diningReviewService;

    @PutMapping("/admin/{id}/{adminReview}/{action}")
    public DiningReview reviewRequest(@PathVariable Long id,@PathVariable AdminReview adminReview, String action){
        if(action.equals("approve")){
            adminReview.setApproveReview(true);
        }
        if(action.equals("reject")){
            adminReview.setApproveReview(false);
        }
        return this.diningReviewService.reviewRequest(id,adminReview);
    }
}
