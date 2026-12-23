package dev.parichay.portfolio.repository;

import dev.parichay.portfolio.model.ContactSubmission;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ContactSubmissionRepository extends MongoRepository<ContactSubmission, String> {
}
