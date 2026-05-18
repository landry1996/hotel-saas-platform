package com.toltect.hotelplatform.inventory.infrastructure.persistence;

import com.toltect.hotelplatform.inventory.domain.model.Room;
import com.toltect.hotelplatform.inventory.domain.port.out.LoadRoomPort;
import com.toltect.hotelplatform.inventory.domain.port.out.SaveRoomPort;
import com.toltect.hotelplatform.inventory.infrastructure.persistence.entity.ChambreJpaEntity;
import com.toltect.hotelplatform.inventory.infrastructure.persistence.repository.ChambreJpaRepository;
import com.toltect.hotelplatform.inventory.infrastructure.persistence.repository.TypeChambreJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class RoomJpaAdapter implements LoadRoomPort, SaveRoomPort {
    private final ChambreJpaRepository chambreRepository;
    private final TypeChambreJpaRepository typeChambreRepository;

    public RoomJpaAdapter(ChambreJpaRepository chambreRepository, TypeChambreJpaRepository typeChambreRepository) {
        this.chambreRepository = chambreRepository;
        this.typeChambreRepository = typeChambreRepository;
    }

    @Override
    public Optional<Room> loadById(UUID roomId) {
        return chambreRepository.findById(roomId).map(InventoryPersistenceMapper::toDomain);
    }

    @Override
    public List<Room> loadAll() {
        return chambreRepository.findAll().stream().map(InventoryPersistenceMapper::toDomain).toList();
    }

    @Override
    public Room save(Room room) {
        ChambreJpaEntity entity = new ChambreJpaEntity();
        entity.setId(room.id());
        entity.setTypeChambre(typeChambreRepository.getReferenceById(room.roomTypeId()));
        entity.setNumeroChambre(room.numeroChambre());
        entity.setEtage(room.etage());
        entity.setAile(room.aile());
        entity.setStatut(room.statut().name());
        entity.setCreatedAt(room.createdAt());
        entity.setUpdatedAt(room.updatedAt());
        return InventoryPersistenceMapper.toDomain(chambreRepository.save(entity));
    }
}
