package com.toltect.hotelplatform.journey.domain.port.in;

import com.toltect.hotelplatform.journey.application.command.SendGuestMessageCommand;
import com.toltect.hotelplatform.journey.application.dto.GuestMessageDto;

import java.util.List;
import java.util.UUID;

public interface InRoomMessagingUseCase {
    GuestMessageDto sendMessage(SendGuestMessageCommand command);
    GuestMessageDto replyMessage(SendGuestMessageCommand command);
    GuestMessageDto markRead(UUID messageId);
    List<GuestMessageDto> getThread(UUID stayId);
}
