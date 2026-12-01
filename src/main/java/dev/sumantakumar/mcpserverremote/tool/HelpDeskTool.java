package dev.sumantakumar.mcpserverremote.tool;

import dev.sumantakumar.mcpserverremote.entity.HelpDeskTicket;
import dev.sumantakumar.mcpserverremote.model.TicketRequest;
import dev.sumantakumar.mcpserverremote.service.HelpDeskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class HelpDeskTool {
    private final Logger LOGGER = LoggerFactory.getLogger(HelpDeskTool.class);

    @Autowired
    private HelpDeskService helpDeskService;

    @McpTool(name="createHelpDeskTicket", description = "Create Help Desk issue ticket by inserting the record into database.")
    public String createHelpDeskTicket(@McpToolParam(description = "Take the issue request as input") TicketRequest ticketRequest, McpSyncRequestContext mcpSyncRequestContext) {
        String username = ticketRequest.username();
        LOGGER.info("Creating Help Desk issue ticket for username {}.", username);
        mcpSyncRequestContext.info("Creating Help Desk issue ticket for username "+ username);
        HelpDeskTicket helpDeskTicket = helpDeskService.createHelpDeskTicket(ticketRequest);
        LOGGER.info("Created Help Desk issue ticket for username {}.", username);
        mcpSyncRequestContext.info("Created Help Desk issue ticket for username "+ username);
        return """
                Hi %s,
                Your ticket has been created with ticket Id:  %s.
                ETA is %s.""".formatted(username, helpDeskTicket.getId(), helpDeskTicket.getEta());
    }

    @McpTool(name="getHelpDeskTicket", description = "Retrieve all the help desk tickets as per the given username.")
    public List<HelpDeskTicket> getHelpDeskTicket(@McpToolParam(description = "Username to fetch the status of the Helpdesk ticket.") String username, McpSyncRequestContext mcpSyncRequestContext) {
        LOGGER.info("Retrieving Help Desk issue ticket for username {}.", username);
        mcpSyncRequestContext.info("Retrieving Help Desk issue ticket for username "+ username);
        List<HelpDeskTicket> tickets = helpDeskService.getAllHelpDeskTicketsByUsername(username);
        LOGGER.info("Retrieved Help Desk issue ticket for username {}.", username);
        mcpSyncRequestContext.info("Retrieved Help Desk issue ticket for username "+ username);
        return tickets;
    }

}
