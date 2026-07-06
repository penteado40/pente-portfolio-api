package com.felipepenteado.portfolioapi.contact;

import com.felipepenteado.portfolioapi.exception.NotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ContactService {

    private final ContactRepository contactRepository;

    public ContactService(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    public ContactResponse submit(ContactRequest request) {
        Contact contact = new Contact();
        contact.setName(request.name());
        contact.setEmail(request.email());
        contact.setMessage(request.message());
        return ContactResponse.from(contactRepository.save(contact));
    }

    public List<ContactResponse> listAll() {
        return contactRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(ContactResponse::from)
                .toList();
    }

    public ContactResponse getById(Long id) {
        return ContactResponse.from(findOrThrow(id));
    }

    public void delete(Long id) {
        contactRepository.delete(findOrThrow(id));
    }

    private Contact findOrThrow(Long id) {
        return contactRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("No contact message with id " + id));
    }
}
