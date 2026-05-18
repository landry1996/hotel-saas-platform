package com.toltect.hotelplatform.restaurant.infrastructure.persistence.entity;

import com.toltect.hotelplatform.restaurant.domain.model.TableStatus;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "dining_table")
public class DiningTableJpaEntity {
    @Id private UUID id;
    @Column(name = "table_number", nullable = false, unique = true) private String tableNumber;
    @Column(nullable = false) private int capacity;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private TableStatus status;
    private String location;
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public String getTableNumber() { return tableNumber; } public void setTableNumber(String tableNumber) { this.tableNumber = tableNumber; }
    public int getCapacity() { return capacity; } public void setCapacity(int capacity) { this.capacity = capacity; }
    public TableStatus getStatus() { return status; } public void setStatus(TableStatus status) { this.status = status; }
    public String getLocation() { return location; } public void setLocation(String location) { this.location = location; }
    public OffsetDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
