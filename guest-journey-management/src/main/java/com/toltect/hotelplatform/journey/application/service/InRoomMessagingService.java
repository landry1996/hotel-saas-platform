package com.toltect.hotelplatform.journey.application.service;

import com.toltect.hotelplatform.journey.application.command.SendGuestMessageCommand;
import com.toltect.hotelplatform.journey.application.dto.GuestMessageDto;
import com.toltect.hotelplatform.journey.domain.model.GuestMessage;
import com.toltect.hotelplatform.journey.domain.model.MessageStatus;
import com.toltect.hotelplatform.journey.domain.port.in.InRoomMessagingUseCase;
import com.toltect.hotelplatform.journey.domain.port.out.LoadGuestMessagePort;
import com.toltect.hotelplatform.journey.domain.port.out.SaveGuestMessagePort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class InRoomMessagingService implements InRoomMessagingUseCase {

    private final SaveGuestMessagePort savePort;
    private final LoadGuestMessagePort loadPort;

    public InRoomMessagingService(SaveGuestMessagePort savePort, LoadGuestMessagePort loadPort) {
        this.savePort = savePort;
        this.loadPort = loadPort;
    }

    @Override
    public GuestMessageDto sendMessage(SendGuestMessageCommand command) {
        return persist(command, null);
    }

    @Override
    public GuestMessageDto replyMessage(SendGuestMessageCommand command) {
        return persist(command, command.parentMessageId());
    }

    @Override
    public GuestMessageDto markRead(UUID messageId) {
        GuestMessage msg = loadPort.loadById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("Message not found: " + messageId));
        OffsetDateTime now = OffsetDateTime.now();
        GuestMessage read = new GuestMessage(msg.id(), msg.guestId(), msg.stayId(), msg.direction(),
                msg.content(), MessageStatus.READ, msg.parentMessageId(), msg.sentAt(), now, msg.createdAt());
        return toDto(savePort.save(read));
    }

    @Override
    @Transactional(readOnly = true)
    public List<GuestMessageDto> getThread(UUID stayId) {
        return loadPort.loadByStayId(stayId).stream().map(this::toDto).toList();
    }

    private GuestMessageDto persist(SendGuestMessageCommand command, UUID parentId) {
        OffsetDateTime now = OffsetDateTime.now();
        GuestMessage message = new GuestMessage(
                UUID.randomUUID(),
                command.guestId(),
                command.stayId(),
                command.direction(),
                command.content(),
                MessageStatus.SENT,
                parentId,
                now,
                null,
                now
        );
        return toDto(savePort.save(message));
    }

    private GuestMessageDto toDto(GuestMessage m) {
        return new GuestMessageDto(m.id(), m.guestId(), m.stayId(), m.direction(),
                m.content(), m.status(), m.parentMessageId(), m.sentAt(), m.readAt(), m.createdAt());
    }
}
