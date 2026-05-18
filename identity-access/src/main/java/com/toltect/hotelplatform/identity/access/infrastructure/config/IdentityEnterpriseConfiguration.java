package com.toltect.hotelplatform.identity.access.infrastructure.config;

import com.toltect.hotelplatform.identity.access.domain.strategy.AccessPolicyStrategy;
import com.toltect.hotelplatform.identity.access.domain.strategy.RefreshTokenRotationStrategy;
import com.toltect.hotelplatform.identity.access.domain.strategy.UuidFamilyRefreshTokenRotationStrategy;
import com.toltect.hotelplatform.identity.access.infrastructure.strategy.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Configuration
public class IdentityEnterpriseConfiguration {
    @Bean
    public RefreshTokenRotationStrategy refreshTokenRotationStrategy() {
        return new UuidFamilyRefreshTokenRotationStrategy();
    }

    @Bean
    public AccessPolicyStrategy accessPolicyStrategy() {
        return new CompositeAccessPolicyStrategy(List.of(
                new TenantScopeAccessPolicyStrategy(),
                new RoleBasedAccessPolicyStrategy(),
                new DepartmentAttributeAccessPolicyStrategy(Set.of("FINANCE", "RECEPTION", "HOUSEKEEPING", "CONCIERGE")),
                new DepartmentResourceAccessPolicyStrategy(Map.of(
                        "FINANCE", "FINANCE",
                        "ACCOUNTING", "FINANCE",
                        "HOUSEKEEPING", "HOUSEKEEPING",
                        "FRONTDESK", "RECEPTION"
                )),
                new OwnershipContextAccessPolicyStrategy(),
                new TenantOwnershipAccessPolicyStrategy()
        ));
    }
}
