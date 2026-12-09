package dev.sumantakumar.mcpserverremote.service.impl;

import dev.sumantakumar.mcpserverremote.entity.HelpDeskTicket;
import dev.sumantakumar.mcpserverremote.model.TicketRequest;
import dev.sumantakumar.mcpserverremote.repository.HelpDeskTicketRepository;
import dev.sumantakumar.mcpserverremote.service.HelpDeskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HelpDeskServiceImpl implements HelpDeskService {
    @Autowired
    private HelpDeskTicketRepository helpDeskTicketRepository;

    @Override
    public HelpDeskTicket createHelpDeskTicket(TicketRequest ticketRequest, String priority, String phone) {
        HelpDeskTicket ticket = HelpDeskTicket.builder()
                .issue(ticketRequest.issue())
                .username(ticketRequest.username())
                .status("OPEN")
                .createdAt(LocalDateTime.now())
                .eta(LocalDateTime.now().plusDays(7))
                .priority(priority)
                .phone(phone)
                .build();
        return helpDeskTicketRepository.save(ticket);
    }

    @Override
    public List<HelpDeskTicket> getAllHelpDeskTicketsByUsername(String username) {
        return helpDeskTicketRepository.findAllByUsername(username);
    }
}
