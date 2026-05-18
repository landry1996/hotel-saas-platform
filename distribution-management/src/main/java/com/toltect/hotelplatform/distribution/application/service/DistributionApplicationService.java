package com.toltect.hotelplatform.distribution.application.service;

import com.toltect.hotelplatform.distribution.application.command.CreateChannelRatePlanCommand;
import com.toltect.hotelplatform.distribution.application.command.CreateDistributionChannelCommand;
import com.toltect.hotelplatform.distribution.application.dto.ChannelRatePlanDto;
import com.toltect.hotelplatform.distribution.application.dto.DistributionChannelDto;
import com.toltect.hotelplatform.distribution.domain.model.ChannelRatePlan;
import com.toltect.hotelplatform.distribution.domain.model.DistributionChannel;
import com.toltect.hotelplatform.distribution.domain.port.in.*;
import com.toltect.hotelplatform.distribution.domain.port.out.*;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class DistributionApplicationService implements CreateDistributionChannelUseCase,
        UpdateChannelActiveStatusUseCase, CreateChannelRatePlanUseCase, DistributionQueryUseCase {

    private final SaveDistributionChannelPort saveChannelPort;
    private final LoadDistributionChannelPort loadChannelPort;
    private final SaveChannelRatePlanPort saveRatePlanPort;
    private final LoadChannelRatePlanPort loadRatePlanPort;

    @Override
    public DistributionChannelDto createChannel(CreateDistributionChannelCommand command) {
        OffsetDateTime now = OffsetDateTime.now();
        DistributionChannel channel = new DistributionChannel(UUID.randomUUID(), command.name(),
                command.type(), command.externalCode(), true, now, now);
        return toDto(saveChannelPort.save(channel));
    }

    @Override
    public DistributionChannelDto setActive(UUID channelId, boolean active) {
        DistributionChannel existing = loadChannelPort.loadById(channelId)
                .orElseThrow(() -> new NotFoundException("Distribution channel not found: " + channelId));
        OffsetDateTime now = OffsetDateTime.now();
        DistributionChannel updated = new DistributionChannel(existing.id(), existing.name(),
                existing.type(), existing.externalCode(), active, existing.createdAt(), now);
        return toDto(saveChannelPort.save(updated));
    }

    @Override
    public ChannelRatePlanDto createRatePlan(CreateChannelRatePlanCommand command) {
        OffsetDateTime now = OffsetDateTime.now();
        ChannelRatePlan ratePlan = new ChannelRatePlan(UUID.randomUUID(), command.channelId(),
                command.name(), command.roomTypeId(), command.rate(), command.currency(),
                command.commissionRate(), true, command.validFrom(), command.validTo(), now, now);
        return toDto(saveRatePlanPort.save(ratePlan));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DistributionChannelDto> listChannels() {
        return loadChannelPort.loadAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChannelRatePlanDto> listRatePlansByChannel(UUID channelId) {
        return loadRatePlanPort.loadByChannelId(channelId).stream().map(this::toDto).toList();
    }

    private DistributionChannelDto toDto(DistributionChannel c) {
        return new DistributionChannelDto(c.id(), c.name(), c.type(), c.externalCode(),
                c.active(), c.createdAt(), c.updatedAt());
    }

    private ChannelRatePlanDto toDto(ChannelRatePlan r) {
        return new ChannelRatePlanDto(r.id(), r.channelId(), r.name(), r.roomTypeId(), r.rate(),
                r.currency(), r.commissionRate(), r.active(), r.validFrom(), r.validTo(),
                r.createdAt(), r.updatedAt());
    }
}
