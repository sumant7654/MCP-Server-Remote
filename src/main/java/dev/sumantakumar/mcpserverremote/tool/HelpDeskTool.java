package dev.sumantakumar.mcpserverremote.tool;

import dev.sumantakumar.mcpserverremote.entity.HelpDeskTicket;
import dev.sumantakumar.mcpserverremote.model.TicketContactInfo;
import dev.sumantakumar.mcpserverremote.model.TicketRequest;
import dev.sumantakumar.mcpserverremote.service.HelpDeskService;
import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.mcp.annotation.context.McpSyncRequestContext;
import org.springframework.ai.mcp.annotation.context.StructuredElicitResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.accept.ContentNegotiationManager;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class HelpDeskTool {
    private final Logger LOGGER = LoggerFactory.getLogger(HelpDeskTool.class);

    private static final String DEFAULT_PRIORITY = "MEDIUM";
    private static final String NO_PHONE_PROVIDED = "N/A";

    @Autowired
    private HelpDeskService helpDeskService;
    @Autowired
    private ContentNegotiationManager contentNegotiationManager;

    @McpTool(name="createHelpDeskTicket", description = "Create Help Desk issue ticket by inserting the record into database.")
    public String createHelpDeskTicket(@McpToolParam(description = "Take the issue request as input") TicketRequest ticketRequest, McpSyncRequestContext mcpSyncRequestContext) {
        String username = ticketRequest.username();
        LOGGER.info("Creating Help Desk issue ticket for username {}.", username);
        mcpSyncRequestContext.info("Creating Help Desk issue ticket for username "+ username);
        String priority = DEFAULT_PRIORITY;
        String contactPhone = NO_PHONE_PROVIDED;
        if(mcpSyncRequestContext.elicitEnabled()){
            mcpSyncRequestContext.info("Asking you for a few extra details before opening this tickets...");
            LOGGER.info("Requesting additional ticket details from the MCP client via elicitation...");

            StructuredElicitResult<TicketContactInfo> elicitResult = mcpSyncRequestContext.elicit(
                    spec -> spec.message("Before we open your support ticket, please choose a priority"
                            + "(LOW, MEDIUM, HIGH or URGENT) and share a contact phone number so our team can reach you."),
                    TicketContactInfo.class);

            LOGGER.info("Elicitation finished with action: {}", elicitResult.action());

            if(elicitResult.action() == McpSchema.ElicitResult.Action.ACCEPT
            && elicitResult.structuredContent() != null){
                TicketContactInfo info = elicitResult.structuredContent();
                if(info.priority() != null && !info.priority().isBlank()){
                    priority = info.priority();
                }
                if(info.contactPhone() != null && !info.contactPhone().isBlank()){
                    contactPhone = info.contactPhone();
                }
                mcpSyncRequestContext.info("Thanks! Using priority '"+priority+"' and conact phone '"+contactPhone+"'.");
            } else {
                mcpSyncRequestContext.info("No extra details provided. Opening the ticket with default priority.");
            }
        } else {
            LOGGER.warn("Connected MCP client does not support elicitation.");
        }
        HelpDeskTicket helpDeskTicket = helpDeskService.createHelpDeskTicket(ticketRequest, priority, contactPhone);
        LOGGER.info("`Created Help Desk issue ticket for username {}.", username);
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

    @McpTool(name="summarizeHelpDeskTickets", description = "Generate friendly, natural-language summary of support tickets that belongs to the given username")
    public String summarizeHelpDeskTickets(@McpToolParam(description = "Username to get retrieve the helpdesk tickets.") String username, McpSyncRequestContext mcpSyncRequestContext) {
        LOGGER.info("Generate ticket summary for username:{}", username);
        mcpSyncRequestContext.info("Generating ticket summary for username "+ username);
        List<HelpDeskTicket> tickets = helpDeskService.getAllHelpDeskTicketsByUsername(username);
        LOGGER.info("Generating ticket summary for username "+ username);
        mcpSyncRequestContext.info("Generating ticket summary for username "+ username);

        if(!mcpSyncRequestContext.sampleEnabled()){
            LOGGER.warn("Connected MCP client does not support sampling. Returning raw ticket data for username:{}", username);
            return """
                Hi %s,
                Your ticket details are: %s
            """.formatted(username, tickets);
        }

        String ticketData = tickets.stream()
                .map(t -> "Ticket #" + t.getId() + " | Issue:" + t.getIssue() + " | Status:" + t.getStatus() + " | ETA:" + t.getEta())
                .collect(Collectors.joining("\n"));

        String systemPrompt = """
                You are a friendly help desk assistant. Using ONLY the ticket data provided by the user,
                write a short, warm summary for the customer about the status of their support tickets.
                Mention how many ticket they have in total, group them by status (OPEN, IN_PROGRESS, CLOSED)
                and reassure them about the ones that are still being worked on. Keep it under 120 words and
                do not invent any information that is not present in the ticket data.""";

        LOGGER.info("REQUEST LLM completion from the MCP client via sampling....");
        mcpSyncRequestContext.info("Asking your AI assistant to summarize "+tickets.size()+" ticket(s) for username: "+username);
        McpSchema.CreateMessageResult result = mcpSyncRequestContext.sample(spec ->
                spec.systemPrompt(systemPrompt)
                        .message("Here are the support tickets for " + username + ":\n" + ticketData));

        String summaryText = ((McpSchema.TextContent) result.content()).text();
        LOGGER.info("Sampling response received. Model used by client: {}", result.model());
        return summaryText;
    }

}
