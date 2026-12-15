package it.sakura.garden.kodamaapi.ticket.service.impl;

import it.sakura.garden.kodamaapi.common.exception.DuplicateResourceException;
import it.sakura.garden.kodamaapi.common.exception.InvalidRequestException;
import it.sakura.garden.kodamaapi.common.exception.InvalidStateException;
import it.sakura.garden.kodamaapi.common.exception.ResourceNotFoundException;
import it.sakura.garden.kodamaapi.common.web.PageResponse;
import it.sakura.garden.kodamaapi.section.model.Section;
import it.sakura.garden.kodamaapi.section.repository.SectionRepository;
import it.sakura.garden.kodamaapi.ticket.dto.TicketCreateRequest;
import it.sakura.garden.kodamaapi.ticket.dto.TicketJoinRequest;
import it.sakura.garden.kodamaapi.ticket.dto.TicketResponse;
import it.sakura.garden.kodamaapi.ticket.mapper.TicketMapper;
import it.sakura.garden.kodamaapi.ticket.model.Ticket;
import it.sakura.garden.kodamaapi.ticket.model.TicketStaff;
import it.sakura.garden.kodamaapi.ticket.repository.TicketRepository;
import it.sakura.garden.kodamaapi.ticket.service.TicketService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Implementazione di {@link TicketService}, con accesso ai dati delegato ai repository. */
@Service
@Transactional(readOnly = true)
public class TicketServiceImpl implements TicketService {

    private static final String RESOURCE = "Ticket";

    private static final Logger log = LoggerFactory.getLogger(TicketServiceImpl.class);

    private final TicketRepository ticketRepository;
    private final SectionRepository sectionRepository;
    private final TicketMapper ticketMapper;

    public TicketServiceImpl(TicketRepository ticketRepository, SectionRepository sectionRepository,
                             TicketMapper ticketMapper) {
        this.ticketRepository = ticketRepository;
        this.sectionRepository = sectionRepository;
        this.ticketMapper = ticketMapper;
    }

    @Override
    public PageResponse<TicketResponse> findAll(Boolean open, String memberDiscordId, Pageable pageable) {
        String member = memberDiscordId == null || memberDiscordId.isBlank() ? null : memberDiscordId.strip();
        return PageResponse.from(ticketRepository.search(open, member, pageable), ticketMapper::toResponse);
    }

    @Override
    public TicketResponse findById(Integer id) {
        return ticketMapper.toResponse(requireById(id));
    }

    @Override
    public TicketResponse findByThreadId(String threadId) {
        return ticketMapper.toResponse(ticketRepository.findByThreadId(threadId)
                .orElseThrow(() -> ResourceNotFoundException.of(RESOURCE, "threadId", threadId)));
    }

    @Override
    @Transactional
    public TicketResponse create(TicketCreateRequest request) {
        if (ticketRepository.findByThreadId(request.publicThreadId()).isPresent()) {
            throw DuplicateResourceException.of(RESOURCE, "publicThreadId", request.publicThreadId());
        }

        Section section = sectionRepository.findById(request.sectionId())
                .orElseThrow(() -> ResourceNotFoundException.of("Section", "id", request.sectionId()));

        Ticket saved = ticketRepository.save(ticketMapper.toEntity(request, section));
        log.info("Aperto ticket id={} memberDiscordId={} sectionId={}", saved.getId(), saved.getMemberDiscordId(),
                section.getId());

        return ticketMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public TicketResponse join(Integer id, TicketJoinRequest request) {
        Ticket ticket = requireById(id);
        if (!ticket.isOpen()) {
            throw new InvalidStateException("Il ticket %d è chiuso: non è possibile parteciparvi".formatted(id));
        }

        if (request.proxy() && ticket.getPrivateThreadId() == null) {
            String privateThreadId = request.privateThreadId();
            if (privateThreadId == null || privateThreadId.isBlank()) {
                throw new InvalidRequestException("privateThreadId è obbligatorio per partecipare in modalità proxy");
            }
            if (ticketRepository.findByThreadId(privateThreadId).isPresent()) {
                throw DuplicateResourceException.of(RESOURCE, "privateThreadId", privateThreadId);
            }
            ticket.setPrivateThreadId(privateThreadId);
        }

        ticket.setProxy(request.proxy());
        ticket.addStaff(new TicketStaff(request.discordId(), request.username()));
        log.info("Partecipazione al ticket id={} discordId={} proxy={}", id, request.discordId(), request.proxy());

        return ticketMapper.toResponse(ticket);
    }

    @Override
    @Transactional
    public TicketResponse close(Integer id) {
        Ticket ticket = requireById(id);
        if (!ticket.isOpen()) {
            throw new InvalidStateException("Il ticket %d è già chiuso".formatted(id));
        }

        ticket.setOpen(false);
        log.info("Chiuso ticket id={}", id);

        return ticketMapper.toResponse(ticket);
    }

    @Override
    @Transactional
    public TicketResponse reopen(Integer id) {
        Ticket ticket = requireById(id);
        if (ticket.isOpen()) {
            throw new InvalidStateException("Il ticket %d è già aperto".formatted(id));
        }

        ticket.setOpen(true);
        log.info("Riaperto ticket id={}", id);

        return ticketMapper.toResponse(ticket);
    }

    private Ticket requireById(Integer id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of(RESOURCE, "id", id));
    }
}
