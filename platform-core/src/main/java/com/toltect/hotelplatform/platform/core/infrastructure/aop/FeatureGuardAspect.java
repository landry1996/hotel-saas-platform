package com.toltect.hotelplatform.platform.core.infrastructure.aop;

import com.toltect.hotelplatform.platform.core.application.service.FeatureAccessService;
import com.toltect.hotelplatform.technical.multitenancy.context.TenantContextHolder;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class FeatureGuardAspect {

    private final FeatureAccessService featureAccessService;

    public FeatureGuardAspect(FeatureAccessService featureAccessService) {
        this.featureAccessService = featureAccessService;
    }

    @Around("@annotation(requiresFeature)")
    public Object guard(ProceedingJoinPoint pjp, RequiresFeature requiresFeature) throws Throwable {
        String tenantCode = TenantContextHolder.getTenantCode();
        if (tenantCode == null) throw new IllegalStateException("No tenant context present");
        if (!featureAccessService.isEnabledByCode(tenantCode, requiresFeature.value())) {
            throw new FeatureNotAvailableException(requiresFeature.value());
        }
        return pjp.proceed();
    }
}
