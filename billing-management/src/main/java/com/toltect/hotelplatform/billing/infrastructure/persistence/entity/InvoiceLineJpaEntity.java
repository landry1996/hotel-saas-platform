package com.toltect.hotelplatform.billing.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "facture_ligne")
public class InvoiceLineJpaEntity {
    @Id
    private UUID id;
    @Column(name = "facture_id", nullable = false)
    private UUID invoiceId;
    @Column(name = "code_ligne", nullable = false)
    private String lineCode;
    @Column(name = "libelle", nullable = false)
    private String label;
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal quantity;
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal unitPrice;
    @Column(nullable = false, precision = 8, scale = 4)
    private BigDecimal taxRate;
    @Column(name = "montant_ht", nullable = false, precision = 19, scale = 4)
    private BigDecimal amountHt;
    @Column(name = "montant_taxe", nullable = false, precision = 19, scale = 4)
    private BigDecimal amountTax;
    @Column(name = "montant_ttc", nullable = false, precision = 19, scale = 4)
    private BigDecimal amountTtc;
    @Column(nullable = false)
    private OffsetDateTime createdAt;
    @Column(nullable = false)
    private OffsetDateTime updatedAt;
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public UUID getInvoiceId(){return invoiceId;} public void setInvoiceId(UUID invoiceId){this.invoiceId=invoiceId;}
    public String getLineCode(){return lineCode;} public void setLineCode(String lineCode){this.lineCode=lineCode;}
    public String getLabel(){return label;} public void setLabel(String label){this.label=label;}
    public BigDecimal getQuantity(){return quantity;} public void setQuantity(BigDecimal quantity){this.quantity=quantity;}
    public BigDecimal getUnitPrice(){return unitPrice;} public void setUnitPrice(BigDecimal unitPrice){this.unitPrice=unitPrice;}
    public BigDecimal getTaxRate(){return taxRate;} public void setTaxRate(BigDecimal taxRate){this.taxRate=taxRate;}
    public BigDecimal getAmountHt(){return amountHt;} public void setAmountHt(BigDecimal amountHt){this.amountHt=amountHt;}
    public BigDecimal getAmountTax(){return amountTax;} public void setAmountTax(BigDecimal amountTax){this.amountTax=amountTax;}
    public BigDecimal getAmountTtc(){return amountTtc;} public void setAmountTtc(BigDecimal amountTtc){this.amountTtc=amountTtc;}
    public OffsetDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(OffsetDateTime createdAt){this.createdAt=createdAt;}
    public OffsetDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(OffsetDateTime updatedAt){this.updatedAt=updatedAt;}
}
