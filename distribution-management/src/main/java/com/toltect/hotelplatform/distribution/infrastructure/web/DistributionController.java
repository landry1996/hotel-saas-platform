package com.toltect.hotelplatform.distribution.infrastructure.web;

import com.toltect.hotelplatform.distribution.application.command.CreateChannelRatePlanCommand;
import com.toltect.hotelplatform.distribution.application.command.CreateDistributionChannelCommand;
import com.toltect.hotelplatform.distribution.application.dto.ChannelRatePlanDto;
import com.toltect.hotelplatform.distribution.application.dto.DistributionChannelDto;
import com.toltect.hotelplatform.distribution.domain.port.in.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/distribution")
@RequiredArgsConstructor
public class DistributionController {

    private final CreateDistributionChannelUseCase createChannelUseCase;
    private final UpdateChannelActiveStatusUseCase updateActiveUseCase;
    private final CreateChannelRatePlanUseCase createRatePlanUseCase;
    private final DistributionQueryUseCase queryUseCase;


    @PostMapping("/channels")
    @ResponseStatus(HttpStatus.CREATED)
    public DistributionChannelDto createChannel(@Valid @RequestBody CreateDistributionChannelCommand command) {
        return createChannelUseCase.createChannel(command);
    }

    @GetMapping("/channels")
    public List<DistributionChannelDto> listChannels() {
        return queryUseCase.listChannels();
    }

    @PatchMapping("/channels/{id}/active")
    public DistributionChannelDto setActive(@PathVariable UUID id, @RequestParam boolean active) {
        return updateActiveUseCase.setActive(id, active);
    }

    @PostMapping("/rate-plans")
    @ResponseStatus(HttpStatus.CREATED)
    public ChannelRatePlanDto createRatePlan(@Valid @RequestBody CreateChannelRatePlanCommand command) {
        return createRatePlanUseCase.createRatePlan(command);
    }

    @GetMapping("/channels/{id}/rate-plans")
    public List<ChannelRatePlanDto> listRatePlans(@PathVariable UUID id) {
        return queryUseCase.listRatePlansByChannel(id);
    }
}
