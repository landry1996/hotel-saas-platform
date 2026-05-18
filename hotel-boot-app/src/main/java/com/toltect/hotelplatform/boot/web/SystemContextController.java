package com.toltect.hotelplatform.boot.web;

import com.toltect.hotelplatform.technical.multitenancy.context.TenantContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/system")
public class SystemContextController {

    @GetMapping("/context")
    public Map<String, Object> context(Authentication authentication) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("tenantCode", Objects.toString(TenantContextHolder.getTenantCode(), "n/a"));
        result.put("schemaName", Objects.toString(TenantContextHolder.getSchemaName(), "n/a"));
        result.put("authenticated", authentication != null);
        result.put("principal", authentication != null ? authentication.getName() : "anonymous");
        return result;
    }
}
