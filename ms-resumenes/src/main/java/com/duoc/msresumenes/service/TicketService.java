package com.duoc.msresumenes.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.duoc.msresumenes.dto.TicketMensaje;
import com.duoc.msresumenes.model.Ticket;
import com.duoc.msresumenes.repository.TicketRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;

    @Transactional
    public void guardar(TicketMensaje mensaje) {
        Ticket ticket = new Ticket();
        ticket.setFechaRegistro(LocalDateTime.now());
        ticketRepository.save(ticket);
    }
}