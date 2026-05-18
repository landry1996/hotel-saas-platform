package com.toltect.hotelplatform.billing.infrastructure.config;

import com.toltect.hotelplatform.billing.domain.strategy.InvoiceNumberGenerationStrategy;
import com.toltect.hotelplatform.billing.domain.strategy.PaymentReferenceGenerationStrategy;
import com.toltect.hotelplatform.billing.infrastructure.strategy.UuidInvoiceNumberGenerationStrategy;
import com.toltect.hotelplatform.billing.infrastructure.strategy.UuidPaymentReferenceGenerationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BillingInfrastructureConfiguration {

    @Bean
    public PaymentReferenceGenerationStrategy paymentReferenceGenerationStrategy() {
        return new UuidPaymentReferenceGenerationStrategy();
    }

    @Bean
    public InvoiceNumberGenerationStrategy invoiceNumberGenerationStrategy() {
        return new UuidInvoiceNumberGenerationStrategy();
    }
}
