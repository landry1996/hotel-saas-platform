package com.toltect.hotelplatform.inventory.infrastructure.persistence;

import com.toltect.hotelplatform.inventory.domain.model.RoomType;
import com.toltect.hotelplatform.inventory.domain.port.out.LoadRoomTypePort;
import com.toltect.hotelplatform.inventory.domain.port.out.SaveRoomTypePort;
import com.toltect.hotelplatform.inventory.infrastructure.persistence.repository.TypeChambreJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class RoomTypeJpaAdapter implements SaveRoomTypePort, LoadRoomTypePort {
    private final TypeChambreJpaRepository repository;

    public RoomTypeJpaAdapter(TypeChambreJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public RoomType save(RoomType roomType) {
        return InventoryPersistenceMapper.toDomain(repository.save(InventoryPersistenceMapper.toEntity(roomType)));
    }

    @Override
    public Optional<RoomType> loadById(UUID roomTypeId) {
        return repository.findById(roomTypeId).map(InventoryPersistenceMapper::toDomain);
    }
}
