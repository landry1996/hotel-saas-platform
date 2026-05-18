package com.toltect.hotelplatform.platform.core.infrastructure.persistence.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "tenant_branding", schema = "platform")
public class TenantBrandingJpaEntity extends PlatformAuditableEntity {

    @Id
    @Column(name = "tenant_id")
    private UUID tenantId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private TenantJpaEntity tenant;

    @Column(name = "logo_url")
    private String logoUrl;
    @Column(name = "logo_mono_url")
    private String logoMonoUrl;
    @Column(name = "favicon_url")
    private String faviconUrl;
    @Column(name = "primary_color", length = 20)
    private String primaryColor;
    @Column(name = "secondary_color", length = 20)
    private String secondaryColor;
    @Column(name = "accent_color", length = 20)
    private String accentColor;
    @Column(name = "public_email_from_name", length = 120)
    private String publicEmailFromName;
    @Column(name = "hero_image_url")
    private String heroImageUrl;
    @Column(name = "login_background_url")
    private String loginBackgroundUrl;

    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
    public TenantJpaEntity getTenant() { return tenant; }
    public void setTenant(TenantJpaEntity tenant) { this.tenant = tenant; }
    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }
    public String getLogoMonoUrl() { return logoMonoUrl; }
    public void setLogoMonoUrl(String logoMonoUrl) { this.logoMonoUrl = logoMonoUrl; }
    public String getFaviconUrl() { return faviconUrl; }
    public void setFaviconUrl(String faviconUrl) { this.faviconUrl = faviconUrl; }
    public String getPrimaryColor() { return primaryColor; }
    public void setPrimaryColor(String primaryColor) { this.primaryColor = primaryColor; }
    public String getSecondaryColor() { return secondaryColor; }
    public void setSecondaryColor(String secondaryColor) { this.secondaryColor = secondaryColor; }
    public String getAccentColor() { return accentColor; }
    public void setAccentColor(String accentColor) { this.accentColor = accentColor; }
    public String getPublicEmailFromName() { return publicEmailFromName; }
    public void setPublicEmailFromName(String publicEmailFromName) { this.publicEmailFromName = publicEmailFromName; }
    public String getHeroImageUrl() { return heroImageUrl; }
    public void setHeroImageUrl(String heroImageUrl) { this.heroImageUrl = heroImageUrl; }
    public String getLoginBackgroundUrl() { return loginBackgroundUrl; }
    public void setLoginBackgroundUrl(String loginBackgroundUrl) { this.loginBackgroundUrl = loginBackgroundUrl; }
}
