package com.toltect.hotelplatform.journey.infrastructure.web;

import com.toltect.hotelplatform.journey.application.command.SendGuestMessageCommand;
import com.toltect.hotelplatform.journey.application.dto.GuestMessageDto;
import com.toltect.hotelplatform.journey.domain.port.in.InRoomMessagingUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/in-room")
public class InRoomController {

    private final InRoomMessagingUseCase messagingUseCase;

    public InRoomController(InRoomMessagingUseCase messagingUseCase) {
        this.messagingUseCase = messagingUseCase;
    }

    @PostMapping("/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public GuestMessageDto sendMessage(@RequestBody SendGuestMessageCommand command) {
        return messagingUseCase.sendMessage(command);
    }

    @PostMapping("/messages/reply")
    @ResponseStatus(HttpStatus.CREATED)
    public GuestMessageDto replyMessage(@RequestBody SendGuestMessageCommand command) {
        return messagingUseCase.replyMessage(command);
    }

    @PostMapping("/messages/{messageId}/read")
    public GuestMessageDto markRead(@PathVariable UUID messageId) {
        return messagingUseCase.markRead(messageId);
    }

    @GetMapping("/messages/stay/{stayId}")
    public List<GuestMessageDto> getThread(@PathVariable UUID stayId) {
        return messagingUseCase.getThread(stayId);
    }
}
