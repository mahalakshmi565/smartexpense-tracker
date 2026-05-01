package com.smartexpense.tracker.controller;

import com.smartexpense.tracker.repository.AccessRequestRepository;
import com.smartexpense.tracker.model.AccessRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    @Autowired
    private AccessRequestRepository accessRequestRepository;

    @ModelAttribute
    public void addGlobalAttributes(Model model) {
        model.addAttribute("pendingCount",
            accessRequestRepository.countByStatus(AccessRequest.Status.PENDING));
    }
}