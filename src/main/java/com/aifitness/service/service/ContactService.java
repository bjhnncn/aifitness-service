package com.aifitness.service.service;

import com.aifitness.service.domain.ContactMessage;
import com.aifitness.service.dto.common.MessageResponse;
import com.aifitness.service.dto.contact.ContactRequest;
import com.aifitness.service.repository.ContactMessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ContactService {

    private final ContactMessageRepository contactMessageRepository;

    public ContactService(ContactMessageRepository contactMessageRepository) {
        this.contactMessageRepository = contactMessageRepository;
    }

    public MessageResponse submit(ContactRequest request) {
        ContactMessage contactMessage = new ContactMessage();
        contactMessage.setEmail(request.email());
        contactMessage.setMessage(request.message());
        contactMessageRepository.save(contactMessage);
        return new MessageResponse("Thanks for reaching out, we'll get back to you soon.");
    }
}

