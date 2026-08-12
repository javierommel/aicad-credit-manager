package com.aicad.api.infra.adapters.out.persistence.mongo;

import com.aicad.api.application.port.out.CreditApplicationRepositoryPort;
import com.aicad.api.application.port.out.LoanRepositoryPort;
import com.aicad.api.application.port.out.PaymentRepositoryPort;
import com.aicad.api.domain.model.credit.CreditApplication;
import com.aicad.api.domain.model.credit.CreditApplicationStatus;
import com.aicad.api.domain.model.credit.Loan;
import com.aicad.api.domain.model.credit.Payment;
import com.aicad.api.domain.model.credit.value.CustomerId;
import com.aicad.api.domain.model.credit.value.InterestRate;
import com.aicad.api.domain.model.credit.value.Money;
import com.aicad.api.domain.model.credit.value.Term;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "credit.persistence.adapter=mongo",
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration"
})
class MongoPersistenceAdapterIT {

    private static final Instant NOW = Instant.parse("2026-07-06T15:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    @Container
    static MongoDBContainer mongo = new MongoDBContainer(DockerImageName.parse("mongo:7.0"));

    @DynamicPropertySource
    static void mongoProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", () -> mongo.getConnectionString() + "/credit_manager_test");
    }

    @Autowired
    private CreditApplicationRepositoryPort creditApplicationRepository;

    @Autowired
    private LoanRepositoryPort loanRepository;

    @Autowired
    private PaymentRepositoryPort paymentRepository;

    @Test
    void savesAndLoadsCreditApplicationThroughMongoAdapter() {
        UUID customerId = UUID.randomUUID();
        CreditApplication application = CreditApplication.create(
                CustomerId.of(customerId),
                Money.ofPositive(new BigDecimal("7500.00"), "USD"),
                Term.of(24),
                "Renovación de vivienda",
                NOW
        );

        CreditApplication saved = creditApplicationRepository.save(application);
        CreditApplication loaded = creditApplicationRepository.findById(saved.id()).orElseThrow();

        assertThat(loaded.customerId().value()).isEqualTo(customerId);
        assertThat(loaded.requestedAmount().amount()).isEqualByComparingTo("7500.00");
        assertThat(loaded.status()).isEqualTo(CreditApplicationStatus.DRAFT);
    }

    @Test
    void savesAndLoadsLoanWithInstallmentsThroughMongoAdapter() {
        CreditApplication application = approvedApplication();
        creditApplicationRepository.save(application);

        Loan loan = Loan.createFromApprovedApplication(
                application,
                Money.ofPositive(new BigDecimal("7500.00"), "USD"),
                InterestRate.of(new BigDecimal("0.18")),
                LocalDate.of(2026, 8, 1),
                NOW
        );

        Loan saved = loanRepository.save(loan);
        Loan loaded = loanRepository.findById(saved.id()).orElseThrow();

        assertThat(loaded.schedule().installments()).hasSize(24);
        assertThat(loaded.principal().amount()).isEqualByComparingTo("7500.00");
    }

    @Test
    void savesAndFindsPaymentByLoanIdAndReferenceThroughMongoAdapter() {
        CreditApplication application = approvedApplication();
        creditApplicationRepository.save(application);

        Loan loan = loanRepository.save(Loan.createFromApprovedApplication(
                application,
                Money.ofPositive(new BigDecimal("7500.00"), "USD"),
                InterestRate.of(new BigDecimal("0.18")),
                LocalDate.of(2026, 8, 1),
                NOW
        ));
        loan.disburse(NOW);
        loanRepository.save(loan);

        Payment payment = Payment.register(loan.id(), Money.ofPositive(new BigDecimal("350.00"), "USD"), "PAY-001", CLOCK);
        paymentRepository.save(payment);

        Payment loaded = paymentRepository.findByLoanIdAndReference(loan.id(), "PAY-001").orElseThrow();
        assertThat(loaded.amount().amount()).isEqualByComparingTo("350.00");
    }

    private CreditApplication approvedApplication() {
        CreditApplication application = CreditApplication.create(
                CustomerId.of(UUID.randomUUID()),
                Money.ofPositive(new BigDecimal("7500.00"), "USD"),
                Term.of(24),
                "Compra de vehículo",
                NOW
        );
        application.submit(NOW);
        application.markUnderReview(NOW);
        application.approve(
                Money.ofPositive(new BigDecimal("7500.00"), "USD"),
                InterestRate.of(new BigDecimal("0.18")),
                NOW
        );
        return application;
    }
}
