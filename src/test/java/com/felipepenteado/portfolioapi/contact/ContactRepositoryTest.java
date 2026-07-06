package com.felipepenteado.portfolioapi.contact;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class ContactRepositoryTest {

    @Autowired
    private ContactRepository contactRepository;

    @Test
    void findsAllContactsOrderedByCreatedAtDescending() throws InterruptedException {
        Contact first = newContact("Alice", "alice@example.com", "First message");
        contactRepository.save(first);
        Thread.sleep(5);
        Contact second = newContact("Bob", "bob@example.com", "Second message");
        contactRepository.save(second);

        List<Contact> result = contactRepository.findAllByOrderByCreatedAtDesc();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Bob");
        assertThat(result.get(1).getName()).isEqualTo("Alice");
    }

    @Test
    void persistsAndReloadsAContact() {
        Contact contact = newContact("Jane", "jane@example.com", "Hello");

        Contact saved = contactRepository.save(contact);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(contactRepository.findById(saved.getId())).isPresent();
    }

    private Contact newContact(String name, String email, String message) {
        Contact contact = new Contact();
        contact.setName(name);
        contact.setEmail(email);
        contact.setMessage(message);
        return contact;
    }
}
