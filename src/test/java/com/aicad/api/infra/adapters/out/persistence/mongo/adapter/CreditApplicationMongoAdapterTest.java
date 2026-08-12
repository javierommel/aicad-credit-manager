package com.aicad.api.infra.adapters.out.persistence.mongo.adapter;

import com.aicad.api.domain.model.credit.CreditApplication;
import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.domain.model.credit.value.Term;
import com.aicad.api.infra.adapters.out.persistence.mongo.document.CreditApplicationDocument;
import com.aicad.api.infra.adapters.out.persistence.mongo.repo.CreditApplicationMongoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreditApplicationMongoAdapterTest {

    private static final Instant NOW = Instant.parse("2026-07-06T15:00:00Z");

    @Mock
    private CreditApplicationMongoRepository repository;

    @InjectMocks
    private CreditApplicationMongoAdapter adapter;

    @Test
    void saveDelegatesToMongoRepository() {
        CreditApplication application = CreditApplication.create(
                CustomerId.of(UUID.randomUUID()),
                Money.ofPositive(new BigDecimal("3000.00"), "USD"),
                Term.of(6),
                "Salud",
                NOW
        );
        when(repository.save(any(CreditApplicationDocument.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CreditApplication saved = adapter.save(application);

        assertThat(saved.id()).isEqualTo(application.id());
        verify(repository).save(any(CreditApplicationDocument.class));
    }

    @Test
    void findByIdDelegatesToMongoRepository() {
        UUID id = UUID.randomUUID();
        CreditApplication application = CreditApplication.create(
                CustomerId.of(UUID.randomUUID()),
                Money.ofPositive(new BigDecimal("3000.00"), "USD"),
                Term.of(6),
                "Salud",
                NOW
        );
        when(repository.findById(id)).thenReturn(Optional.of(
                com.aicad.api.infra.adapters.out.persistence.mongo.mapper.CreditApplicationMongoMapper.toDocument(application)
        ));

        Optional<CreditApplication> found = adapter.findById(id);

        assertThat(found).isPresent();
        assertThat(found.orElseThrow().purpose()).isEqualTo("Salud");
    }
}
