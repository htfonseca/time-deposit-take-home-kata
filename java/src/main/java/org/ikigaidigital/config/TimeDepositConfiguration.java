package org.ikigaidigital.config;

import org.ikigaidigital.timedeposit.service.TimeDepositCalculator;
import org.ikigaidigital.timedeposit.service.interest.BasicInterestRule;
import org.ikigaidigital.timedeposit.service.interest.PremiumInterestRule;
import org.ikigaidigital.timedeposit.service.interest.StudentInterestRule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.List;

@Configuration
class TimeDepositConfiguration {
    @Bean
    TimeDepositCalculator timeDepositCalculator() {
        return new TimeDepositCalculator(List.of(
                new BasicInterestRule(),
                new StudentInterestRule(),
                new PremiumInterestRule()));
    }

    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }
}
