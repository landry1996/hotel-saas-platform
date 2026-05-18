package com.toltect.hotelplatform.billing.infrastructure.persistence;

import com.toltect.hotelplatform.billing.domain.model.InvoiceLine;
import com.toltect.hotelplatform.technical.testing.AbstractPostgresContainerTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(InvoiceLineJpaAdapter.class)
class InvoiceLineJpaAdapterIT extends AbstractPostgresContainerTest {

    @Autowired
    private InvoiceLineJpaAdapter invoiceLineJpaAdapter;

    @Test
    void shouldSaveAndLoadInvoiceLineByInvoiceId() {
        UUID invoiceId = UUID.randomUUID();
        OffsetDateTime now = OffsetDateTime.now();
        InvoiceLine line = new InvoiceLine(UUID.randomUUID(), invoiceId, "ROOM", "Night stay", new BigDecimal("2.0"), new BigDecimal("100.00"), new BigDecimal("0.15"), new BigDecimal("200.00"), new BigDecimal("30.00"), new BigDecimal("230.00"), now, now);

        invoiceLineJpaAdapter.save(line);

        assertThat(invoiceLineJpaAdapter.loadByInvoiceId(invoiceId))
                .hasSize(1)
                .first()
                .extracting(InvoiceLine::lineCode, InvoiceLine::amountTtc)
                .containsExactly("ROOM", new BigDecimal("230.00"));
    }
}
