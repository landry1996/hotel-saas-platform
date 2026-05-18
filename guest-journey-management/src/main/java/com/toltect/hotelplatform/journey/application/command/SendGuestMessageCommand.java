package com.toltect.hotelplatform.journey.application.command;

import com.toltect.hotelplatform.journey.domain.model.MessageDirection;

import java.util.UUID;

public record SendGuestMessageCommand(
        UUID guestId,
        UUID stayId,
        MessageDirection direction,
        String content,
        UUID parentMessageId
) {}
