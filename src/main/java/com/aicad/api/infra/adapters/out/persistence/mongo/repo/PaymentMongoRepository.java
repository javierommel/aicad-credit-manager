package com.aicad.api.infra.adapters.out.persistence.mongo.repo;

import com.aicad.api.infra.adapters.out.persistence.mongo.document.PaymentDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentMongoRepository extends MongoRepository<PaymentDocument, UUID> {

    Optional<PaymentDocument> findByLoanIdAndReference(UUID loanId, String reference);
}
