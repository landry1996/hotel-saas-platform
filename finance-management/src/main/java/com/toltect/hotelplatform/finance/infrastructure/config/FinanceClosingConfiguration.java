package com.toltect.hotelplatform.finance.infrastructure.config;

import com.toltect.hotelplatform.finance.domain.port.out.LoadAccountingPeriodPort;
import com.toltect.hotelplatform.finance.domain.port.out.SaveAccountingPeriodPort;
import com.toltect.hotelplatform.finance.domain.strategy.ClosingStepStrategy;
import com.toltect.hotelplatform.finance.infrastructure.strategy.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class FinanceClosingConfiguration {

    @Bean
    public List<ClosingStepStrategy> closingStepStrategies(LoadAccountingPeriodPort loadAccountingPeriodPort,
                                                            SaveAccountingPeriodPort saveAccountingPeriodPort) {
        return List.of(
                new ValidateNoPendingPostingStepStrategy(),
                new LockAccountingPeriodStepStrategy(loadAccountingPeriodPort, saveAccountingPeriodPort),
                new GenerateTrialBalanceStepStrategy(),
                new MarkPeriodClosedStepStrategy(loadAccountingPeriodPort, saveAccountingPeriodPort)
        );
    }
}
