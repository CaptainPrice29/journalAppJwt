package com.project.journalApp.service;

import lombok.extern.slf4j.Slf4j;
import com.project.journalApp.entity.JournalEntry;
import com.project.journalApp.model.User;
import com.project.journalApp.repository.JournalEntryRepository;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class JournalEntryService {

    @Autowired
    private JournalEntryRepository journalEntryRepository;

    @Autowired
    private UserService userService;

    // private static final Logger logger = LoggerFactory.getLogger(JournalEntryService.class);



    // @Transactional
    public void saveEntry(JournalEntry journalEntry, String userName) {
        try {
            System.out.println("Saving journal entry for user: " + userName);
            System.out.println("Journal entry: " + journalEntry);
            User user = userService.findByUsername(userName)
                    .orElseThrow(() -> new RuntimeException("User not found: " + userName));
            System.out.println("User found: " + user);
            journalEntry.setDate(LocalDateTime.now());
            JournalEntry saved = journalEntryRepository.save(journalEntry);
            user.getJournalEntries().add(saved);
            userService.saveUser(user);
        } catch (Exception e) {
            // logger.error("Error saving journal entry for user {}: {}", userName, e.getMessage());
            log.error("Error saving journal entry for user {}: {}", userName, e.getMessage());
            throw new RuntimeException("An error occurred while saving the entry.", e);
        }
    }

    // public void saveEntry(JournalEntry journalEntry) {
    //     journalEntryRepository.save(journalEntry);
    // }

    public List<JournalEntry> getAll() {
        return journalEntryRepository.findAll();
    }

    public Optional<JournalEntry> findById(ObjectId id) {
        return journalEntryRepository.findById(id);
    }

    // @Transactional
    public boolean deleteById(ObjectId id, String userName) {
        boolean removed = false;
        try {
            User user = userService.findByUsername(userName)
                    .orElseThrow(() -> new RuntimeException("User not found: " + userName));
            removed = user.getJournalEntries().removeIf(x -> x.getId().equals(id));
            if (removed) {
                userService.saveUser(user);
                journalEntryRepository.deleteById(id);
            }
        } catch (Exception e) {
            log.error("Error deleting journal entry with id {} for user {}: {}", id, userName, e.getMessage());
            throw new RuntimeException("An error occurred while deleting the entry.", e);
        }
        return removed;
    }

}