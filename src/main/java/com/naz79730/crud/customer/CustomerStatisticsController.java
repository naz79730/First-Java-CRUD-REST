package com.naz79730.crud.customer;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers/statistics")
public class CustomerStatisticsController {

    private static final String CONTRIBUTOR_STUDENT_ID = "79732";

    private final CustomerService service;

    public CustomerStatisticsController(CustomerService service) {
        this.service = service;
    }

    @GetMapping
    public StatisticsResponse getStatistics() {
        return new StatisticsResponse(service.count(), CONTRIBUTOR_STUDENT_ID);
    }

    public record StatisticsResponse(long totalCustomers, String contributorStudentId) {
    }
}
