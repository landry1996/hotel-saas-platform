package com.toltect.hotelplatform.platform.core.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "hotelplatform.platform.domains")
public class PlatformDomainProperties {

    private String baseDomain = "hotelplatform.local";
    private String customDomainCnameTarget = "cname.hotelplatform.local";
    private String verificationTxtPrefix = "_hotelplatform-verification";
    private String verificationMode = "mock";

    public String getBaseDomain() { return baseDomain; }
    public void setBaseDomain(String baseDomain) { this.baseDomain = baseDomain; }

    public String getCustomDomainCnameTarget() { return customDomainCnameTarget; }
    public void setCustomDomainCnameTarget(String customDomainCnameTarget) { this.customDomainCnameTarget = customDomainCnameTarget; }

    public String getVerificationTxtPrefix() { return verificationTxtPrefix; }
    public void setVerificationTxtPrefix(String verificationTxtPrefix) { this.verificationTxtPrefix = verificationTxtPrefix; }

    public String getVerificationMode() { return verificationMode; }
    public void setVerificationMode(String verificationMode) { this.verificationMode = verificationMode; }
}
