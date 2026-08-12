package com.aicad.api.infra.adapters.out.persistence.mongo.repo;

import com.aicad.api.infra.adapters.out.persistence.mongo.document.CreditApplicationDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.UUID;

public interface CreditApplicationMongoRepository extends MongoRepository<CreditApplicationDocument, UUID> {
}
