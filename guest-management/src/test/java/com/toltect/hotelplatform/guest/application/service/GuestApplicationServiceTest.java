package com.toltect.hotelplatform.guest.application.service;

import com.toltect.hotelplatform.guest.application.command.RegisterGuestCommand;
import com.toltect.hotelplatform.guest.application.command.UpdateGuestCommand;
import com.toltect.hotelplatform.guest.application.dto.GuestDto;
import com.toltect.hotelplatform.guest.domain.model.Guest;
import com.toltect.hotelplatform.guest.domain.model.GuestStatus;
import com.toltect.hotelplatform.guest.domain.port.out.LoadGuestPort;
import com.toltect.hotelplatform.guest.domain.port.out.SaveGuestPort;
import com.toltect.hotelplatform.shared.kernel.exception.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GuestApplicationServiceTest {

    private GuestApplicationService service;
    private InMemoryGuestPort port;

    @BeforeEach
    void setUp() {
        port = new InMemoryGuestPort();
        service = new GuestApplicationService(port, port);
    }

    @Test
    void register_creates_active_guest() {
        RegisterGuestCommand cmd = new RegisterGuestCommand("Dupont", "Jean", "jean@example.com",
                "+2301234567", "MU", "PASSPORT", "P123456", "fr", null);
        GuestDto dto = service.register(cmd);
        assertThat(dto.nom()).isEqualTo("Dupont");
        assertThat(dto.status()).isEqualTo(GuestStatus.ACTIVE);
        assertThat(dto.id()).isNotNull();
    }

    @Test
    void register_requires_non_blank_nom() {
        RegisterGuestCommand cmd = new RegisterGuestCommand("", "Jean", "jean@example.com",
                null, null, null, null, null, null);
        assertThatThrownBy(() -> service.register(cmd))
                .hasMessageContaining("obligatoire");
    }

    @Test
    void update_changes_guest_fields() {
        GuestDto created = service.register(new RegisterGuestCommand("Ancien", "Nom", "a@b.com",
                null, null, null, null, null, null));
        UpdateGuestCommand upd = new UpdateGuestCommand("Nouveau", "Prenom", "nouveau@b.com",
                "+2309999999", "FR", null, null, "en", "VIP client");
        GuestDto updated = service.update(created.id(), upd);
        assertThat(updated.nom()).isEqualTo("Nouveau");
        assertThat(updated.email()).isEqualTo("nouveau@b.com");
        assertThat(updated.status()).isEqualTo(GuestStatus.ACTIVE);
        assertThat(updated.createdAt()).isEqualTo(created.createdAt());
    }

    @Test
    void update_throws_when_guest_not_found() {
        assertThatThrownBy(() -> service.update(UUID.randomUUID(),
                new UpdateGuestCommand("X", null, null, null, null, null, null, null, null)))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void findByEmail_returns_guest() {
        service.register(new RegisterGuestCommand("Martin", "Paul", "paul@hotel.com",
                null, null, null, null, null, null));
        Optional<GuestDto> found = service.findByEmail("paul@hotel.com");
        assertThat(found).isPresent();
        assertThat(found.get().nom()).isEqualTo("Martin");
    }

    @Test
    void findByEmail_case_insensitive() {
        service.register(new RegisterGuestCommand("Martin", "Paul", "PAUL@HOTEL.COM",
                null, null, null, null, null, null));
        assertThat(service.findByEmail("paul@hotel.com")).isPresent();
    }

    @Test
    void findAll_returns_all_guests() {
        service.register(new RegisterGuestCommand("A", null, null, null, null, null, null, null, null));
        service.register(new RegisterGuestCommand("B", null, null, null, null, null, null, null, null));
        assertThat(service.findAll()).hasSize(2);
    }

    // ---- in-memory double ----

    static class InMemoryGuestPort implements LoadGuestPort, SaveGuestPort {
        private final java.util.Map<UUID, Guest> store = new java.util.LinkedHashMap<>();

        @Override
        public Guest save(Guest guest) {
            store.put(guest.id(), guest);
            return guest;
        }

        @Override
        public Optional<Guest> loadById(UUID guestId) {
            return Optional.ofNullable(store.get(guestId));
        }

        @Override
        public Optional<Guest> loadByEmail(String email) {
            return store.values().stream()
                    .filter(g -> email != null && email.equalsIgnoreCase(g.email()))
                    .findFirst();
        }

        @Override
        public List<Guest> loadAll() {
            return List.copyOf(store.values());
        }
    }
}
