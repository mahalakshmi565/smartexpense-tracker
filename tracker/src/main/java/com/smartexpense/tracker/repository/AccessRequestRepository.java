package com.smartexpense.tracker.repository;

import com.smartexpense.tracker.model.AccessRequest;
import com.smartexpense.tracker.model.AccessRequest.Status;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccessRequestRepository extends JpaRepository<AccessRequest, Long> {

    long countByStatus(Status status);

}