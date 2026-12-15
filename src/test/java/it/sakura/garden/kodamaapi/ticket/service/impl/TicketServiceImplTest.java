package it.sakura.garden.kodamaapi.ticket.service.impl;

import it.sakura.garden.kodamaapi.common.exception.InvalidRequestException;
import it.sakura.garden.kodamaapi.common.exception.InvalidStateException;
import it.sakura.garden.kodamaapi.section.model.Section;
import it.sakura.garden.kodamaapi.section.repository.SectionRepository;
import it.sakura.garden.kodamaapi.ticket.dto.TicketJoinRequest;
import it.sakura.garden.kodamaapi.ticket.dto.TicketResponse;
import it.sakura.garden.kodamaapi.ticket.mapper.TicketMapper;
import it.sakura.garden.kodamaapi.ticket.model.Ticket;
import it.sakura.garden.kodamaapi.ticket.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/** Verifica la partecipazione dello Staff ai ticket, diretta e in modalità proxy. */
@ExtendWith(MockitoExtension.class)
class TicketServiceImplTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private SectionRepository sectionRepository;

    private TicketServiceImpl ticketService;

    private Ticket ticket;

    @BeforeEach
    void setUp() {
        ticketService = new TicketServiceImpl(ticketRepository, sectionRepository, new TicketMapper());
        ticket = new Ticket("111", "membro", new Section("Social", "social"), "Aiuto", "9001");
    }

    @Test
    @DisplayName("in modalità proxy serve il thread dello Staff, se il ticket non ne ha già uno")
    void proxyRequiresPrivateThread() {
        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));

        assertThatThrownBy(() -> ticketService.join(1, new TicketJoinRequest("222", "staff", true, null)))
                .isInstanceOf(InvalidRequestException.class);
        assertThat(ticket.getProxy()).isNull();
    }

    @Test
    @DisplayName("un secondo membro in proxy usa il thread dello Staff già esistente e ognuno compare una volta")
    void proxyReusesPrivateThread() {
        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));
        when(ticketRepository.findByThreadId("9100")).thenReturn(Optional.empty());

        ticketService.join(1, new TicketJoinRequest("222", "staff", true, "9100"));
        ticketService.join(1, new TicketJoinRequest("222", "staff", true, null));
        TicketResponse response = ticketService.join(1, new TicketJoinRequest("333", "staff2", true, "9999"));

        assertThat(response.proxy()).isTrue();
        assertThat(response.privateThreadId()).isEqualTo("9100");
        assertThat(response.staff()).extracting(TicketResponse.Staff::discordId).containsExactly("222", "333");
    }

    @Test
    @DisplayName("la partecipazione diretta imposta la modalità proxy a false")
    void directJoinDisablesProxy() {
        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));

        TicketResponse response = ticketService.join(1, new TicketJoinRequest("222", "staff", false, null));

        assertThat(response.proxy()).isFalse();
        assertThat(response.privateThreadId()).isNull();
    }

    @Test
    @DisplayName("non si può partecipare a un ticket chiuso, né chiuderlo due volte")
    void closedTicket() {
        when(ticketRepository.findById(1)).thenReturn(Optional.of(ticket));

        assertThat(ticketService.close(1).isOpen()).isFalse();
        assertThatThrownBy(() -> ticketService.close(1)).isInstanceOf(InvalidStateException.class);
        assertThatThrownBy(() -> ticketService.join(1, new TicketJoinRequest("222", "staff", false, null)))
                .isInstanceOf(InvalidStateException.class);
        assertThat(ticketService.reopen(1).isOpen()).isTrue();
    }
}
