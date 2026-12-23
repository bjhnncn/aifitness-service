package com.aifitness.service.controller;

import com.aifitness.service.dto.common.MessageResponse;
import com.aifitness.service.dto.contact.ContactRequest;
import com.aifitness.service.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/contact")
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping
    public MessageResponse contact(@Valid @RequestBody ContactRequest request) {
        return contactService.submit(request);
    }
}

