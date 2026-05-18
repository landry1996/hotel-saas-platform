package com.toltect.hotelplatform.distribution.application.service;

import com.toltect.hotelplatform.distribution.application.command.TriggerInventorySyncCommand;
import com.toltect.hotelplatform.distribution.application.dto.InventoryAvailabilityDto;
import com.toltect.hotelplatform.distribution.application.dto.SyncResultDto;
import com.toltect.hotelplatform.distribution.domain.model.DistributionChannel;
import com.toltect.hotelplatform.distribution.domain.model.SyncStatus;
import com.toltect.hotelplatform.distribution.domain.port.in.InventorySyncUseCase;
import com.toltect.hotelplatform.distribution.domain.port.out.LoadDistributionChannelPort;
import com.toltect.hotelplatform.distribution.infrastructure.channel.ChannelAdapterRegistry;
import com.toltect.hotelplatform.inventory.application.dto.RoomDto;
import com.toltect.hotelplatform.inventory.domain.port.in.RoomAvailabilityUseCase;
import com.toltect.hotelplatform.inventory.domain.port.in.RoomLookupUseCase;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class InventorySyncService implements InventorySyncUseCase {

    private final LoadDistributionChannelPort loadChannelPort;
    private final RoomLookupUseCase roomLookupUseCase;
    private final RoomAvailabilityUseCase roomAvailabilityUseCase;
    private final ChannelAdapterRegistry adapterRegistry;

    @Override
    public SyncResultDto syncInventory(TriggerInventorySyncCommand command) {
        DistributionChannel channel = loadChannelPort.loadById(command.channelId())
                .orElseThrow(() -> new NotFoundException("Channel not found: " + command.channelId()));

        if (!channel.active()) {
            return new SyncResultDto(SyncStatus.FAILED, 0, 1,
                    List.of("Channel is inactive"), OffsetDateTime.now());
        }

        if (!adapterRegistry.hasAdapter(channel.externalCode())) {
            return new SyncResultDto(SyncStatus.FAILED, 0, 1,
                    List.of("No connectivity adapter registered for provider: " + channel.externalCode()),
                    OffsetDateTime.now());
        }

        List<RoomDto> allRooms = roomLookupUseCase.findAll();
        List<InventoryAvailabilityDto> availability = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        LocalDate current = command.from();
        while (!current.isAfter(command.to())) {
            final LocalDate date = current;
            Map<UUID, Integer> countByType = new HashMap<>();
            for (RoomDto room : allRooms) {
                try {
                    if (roomAvailabilityUseCase.isAvailable(room.id(), date, date.plusDays(1))) {
                        countByType.merge(room.roomTypeId(), 1, Integer::sum);
                    }
                } catch (Exception e) {
                    errors.add("Room " + room.id() + " on " + date + ": " + e.getMessage());
                }
            }
            countByType.forEach((roomTypeId, count) ->
                    availability.add(new InventoryAvailabilityDto(
                            roomTypeId, roomTypeId.toString(), date, count)));
            current = current.plusDays(1);
        }

        try {
            SyncResultDto result = adapterRegistry.getAdapter(channel.externalCode())
                    .pushInventory(availability);
            if (!errors.isEmpty()) {
                return new SyncResultDto(SyncStatus.PARTIAL, result.itemsProcessed(),
                        errors.size(), errors, result.syncedAt());
            }
            return result;
        } catch (Exception e) {
            errors.add("Push failed: " + e.getMessage());
            return new SyncResultDto(SyncStatus.FAILED, 0, errors.size(), errors, OffsetDateTime.now());
        }
    }
}
