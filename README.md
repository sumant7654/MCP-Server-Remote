[![M8ven Score](https://m8ven.ai/badge/mcp/sumant7654-mcp-server-remote-ccsck2?v=5f1be9bc81f36bc6a571a6019a832eab)](https://m8ven.ai/mcp/sumant7654-mcp-server-remote-ccsck2?s=readme)

# Spring AI MCP Remote HelpDesk Server

A remote **Model Context Protocol (MCP) Server** built using Java, Spring Boot, Spring AI, and MySQL.

This project exposes HelpDesk ticket management capabilities as MCP tools, allowing AI assistants and MCP-compatible clients to interact with support ticket data.

The server supports ticket creation, ticket retrieval, and AI-powered ticket summarization through MCP Sampling, where the connected MCP client provides the language model capabilities.

## 🚀 Features

- **Create HelpDesk Tickets:** Create support tickets and persist them in MySQL.
- **Retrieve HelpDesk Tickets:** Fetch all support tickets associated with a specific username.
- **AI-Powered Ticket Summarization:** Generate friendly, natural-language summaries of support tickets.
- **MCP Sampling:** Delegate LLM inference to the connected MCP client.
- **MCP Notifications:** Send informational notifications to connected MCP clients during tool execution.
- **Remote MCP Connectivity:** Expose MCP capabilities over Streamable HTTP transport.
- **Database Integration:** Persist ticket information using Spring Data JPA and MySQL.

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java | Programming Language |
| Spring Boot | Application Framework |
| Spring AI | MCP Server Integration |
| Model Context Protocol (MCP) | AI Tool Communication |
| Spring Data JPA | Database Persistence |
| MySQL | Relational Database |
| Maven | Build and Dependency Management |
| Lombok | Boilerplate Code Reduction |

## 🏗️ Architecture

```text
                    MCP Client
                         |
                         |
                  Streamable HTTP
                         |
                         v
               Spring AI MCP Server
                         |
                         v
                    HelpDeskTool
                         |
             +-----------+-----------+
             |           |           |
             v           v           v
          Create      Retrieve    Summarize
          Ticket      Tickets      Tickets
             |           |           |
             +-----------+-----------+
                         |
                         v
                  HelpDeskService
                         |
                         v
              HelpDeskTicketRepository
                         |
                         v
                      MySQL
                         |
                         |
                MCP Sampling Request
                         |
                         v
                     MCP Client
                         |
                         v
                      LLM Model
                         |
                         v
                Natural Language Summary
```

## 📂 Project Structure

```text
MCP-Server-Remote/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── dev/sumantakumar/mcpserverremote/
│       │       │
│       │       ├── entity/
│       │       │   └── HelpDeskTicket.java
│       │       │
│       │       ├── model/
│       │       │   └── TicketRequest.java
│       │       │
│       │       ├── repository/
│       │       │   └── HelpDeskTicketRepository.java
│       │       │
│       │       ├── service/
│       │       │   ├── HelpDeskService.java
│       │       │   └── impl/
│       │       │       └── HelpDeskServiceImpl.java
│       │       │
│       │       ├── tool/
│       │       │   └── HelpDeskTool.java
│       │       │
│       │       └── McpServerRemoteApplication.java
│       │
│       └── resources/
│           └── application.properties
│
├── pom.xml
│
└── README.md
```

## ⚙️ Getting Started

### Prerequisites

Make sure you have installed:

- Java 21 or later (compatible with your Spring Boot version).
- Maven 3.9+
- MySQL 8+
- An MCP-compatible client supporting Streamable HTTP.
- An MCP client supporting Sampling for AI-powered summaries.

### 1. Clone the Repository

```bash
git clone <YOUR_REPOSITORY_URL>
cd MCP-Server-Remote
```

### 2. Create MySQL Database

Execute the following SQL command:

```sql
CREATE DATABASE testdb;
```

### 3. Configure application.properties

Update `src/main/resources/application.properties`:

```properties
spring.application.name=MCP-Server-Remote

# MCP Server Configuration
spring.ai.mcp.server.protocol=streamable
spring.ai.mcp.server.name=spring-ai-mcp-server

# Spring Boot Configuration
spring.main.banner-mode=off

# MySQL Configuration
spring.datasource.url=jdbc:mysql://127.0.0.1:3306/testdb
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD:root}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
```

**Note:** Update the database username and password according to your MySQL configuration. For production deployments, use environment variables or a secrets manager.

### 4. Build the Application

```bash
mvn clean package
```

### 5. Run the MCP Server

Using Maven:

```bash
mvn spring-boot:run
```

Alternatively, run the packaged JAR:

```bash
java -jar target/MCP-Server-Remote-0.0.1-SNAPSHOT.jar
```

The application starts on port `8080` by default.

## 🔧 Available MCP Tools

The server currently exposes the following MCP tools:

### 1. createHelpDeskTicket

Creates a new HelpDesk ticket for a user.

**Input:**

```json
{
  "issue": "Unable to login into my banking application",
  "username": "sumanta"
}
```

**Functionality:**

- Accepts username and issue description.
- Creates a new ticket in MySQL.
- Assigns the initial status as `OPEN`.
- Sets the ticket creation timestamp.
- Calculates an estimated resolution date of 7 days.

**Sample Response:**

```text
Hi sumanta,
Your ticket has been created with ticket Id: 1.
ETA is 2026-12-11T16:00:00.
```

### 2. getHelpDeskTicket

Retrieves all HelpDesk tickets associated with a username.

**Input:**

```json
"sumanta"
```

**Functionality:**

- Retrieves tickets using the username.
- Returns ticket records, including ID, issue, status, creation date, and ETA.

### 3. summarizeHelpDeskTickets

Generates an AI-powered natural-language summary of a user's support tickets.

**Input:**

```json
"sumanta"
```

**Functionality:**

1. Retrieves all tickets associated with the username.
2. Checks whether the connected MCP client supports Sampling.
3. Sends ticket information and system instructions to the MCP client.
4. The MCP client invokes its configured LLM.
5. Returns a friendly, concise summary.

**System Prompt:**

```text
You are a friendly help desk assistant.

Using ONLY the ticket data provided by the user,
write a short, warm summary for the customer about
the status of their support tickets.

Mention how many tickets they have in total,
group them by status (OPEN, IN_PROGRESS, CLOSED),
and reassure them about the ones that are still
being worked on.

Keep it under 120 words and do not invent any
information that is not present in the ticket data.
```

**Important:** Sampling is performed by the connected MCP client. The server does not need to configure its own LLM for this feature.

If the MCP client does not support Sampling, the tool returns the raw ticket information instead.

## 🤖 MCP Client Configuration

To connect this remote server, configure your MCP-compatible client with the Streamable HTTP endpoint.

Example configuration:

```json
{
  "mcpServers": {
    "helpdesk": {
      "url": "http://localhost:8080/mcp"
    }
  }
}
```

**Note:** Verify the actual MCP endpoint exposed by your Spring AI version and configuration.

For MCP clients running inside Docker, use an address accessible from the container:

```text
http://host.docker.internal:8080/mcp
```

Ensure that the server is reachable from the MCP client environment.

## 🔄 MCP Sampling Workflow

MCP Sampling enables an MCP server to request an LLM completion through the connected MCP client.

In this project, `summarizeHelpDeskTickets` uses the following implementation:

```java
McpSchema.CreateMessageResult result =
        mcpSyncRequestContext.sample(spec ->
                spec.systemPrompt(systemPrompt)
                    .message(
                        "Here are the support tickets for "
                        + username + ":\n" + ticketData
                    )
        );
```

**Workflow:**

1. MCP client invokes `summarizeHelpDeskTickets`.
2. MCP server retrieves the user's tickets.
3. MCP server sends a Sampling request to the MCP client.
4. MCP client processes the request using its configured LLM.
5. The generated response is returned to the MCP server.
6. The MCP server returns the summary to the original caller.

This architecture keeps model execution on the client side and allows the server to remain independent of a specific LLM provider.

## 📊 Database Schema

The application uses a `helpdesk_tickets` table.

| Column | Data Type | Description |
|---|---|---|
| id | BIGINT | Primary key |
| username | VARCHAR | Ticket owner's username |
| issue | VARCHAR | Issue description |
| status | VARCHAR | Ticket status |
| created_at | DATETIME | Ticket creation timestamp |
| eta | DATETIME | Estimated resolution date |

**Supported ticket statuses:**

- `OPEN`
- `IN_PROGRESS`
- `CLOSED`

The table is managed through Spring Data JPA and Hibernate.

## 🔐 Security Considerations

For production deployment:

- Secure the MCP endpoint using authentication and authorization.
- Validate and sanitize incoming tool parameters.
- Avoid exposing database credentials in source control.
- Restrict ticket access to authorized users.
- Configure HTTPS for remote MCP communication.
- Apply rate limiting to prevent tool abuse.
- Avoid logging sensitive user or ticket information.

## 🛣️ Future Enhancements

- Update ticket status.
- Retrieve a ticket using its ID.
- Close existing tickets.
- Assign tickets to support engineers.
- Implement priority-based ticket management.
- Add asynchronous ticket processing with MCP progress notifications.
- Implement ticket resolution workflows.
- Add audit logging and monitoring.
- Support multiple MCP clients and LLM providers.

## 👨‍💻 Author

**Sumanta Kumar Sahoo**

Software Engineer | Java | Spring Boot | FinTech | AI & MCP

- GitHub: [sumant7654](https://github.com/sumant7654)
- Portfolio: [sumantakumar.dev](https://sumantakumar.dev)

---

⭐ If you find this project useful, consider giving it a star!
