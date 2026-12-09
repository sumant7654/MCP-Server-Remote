package dev.sumantakumar.mcpserverremote.service;

import dev.sumantakumar.mcpserverremote.entity.HelpDeskTicket;
import dev.sumantakumar.mcpserverremote.model.TicketRequest;

import java.util.List;

public interface HelpDeskService {
    HelpDeskTicket createHelpDeskTicket(TicketRequest ticketRequest, String priority, String contactPhone);

    List<HelpDeskTicket> getAllHelpDeskTicketsByUsername(String username);
}
