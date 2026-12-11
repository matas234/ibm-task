# Comment-to-Ticket

A Spring Boot service that stores user comments and uses a Hugging Face model to
decide which ones should become support tickets. A ticket gets a title, a category
(bug, feature, billing, account, other), a priority (low, medium, high) and a
short summary. Comments and tickets are stored in an embedded H2 database. A small
web page lets you submit comments and see the tickets.

## Requirements

- Java 25 (Maven comes with the project as `mvnw`)
- A Hugging Face access token with the "Make calls to Inference Providers"
  permission: https://huggingface.co/settings/tokens

## Run

```sh
export HF_TOKEN=hf_...        # PowerShell: $env:HF_TOKEN = "hf_..."
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

Then open http://localhost:8080.

Without a token the app still starts and saves comments. It skips the analysis,
so no tickets are created.

## API

| Method | Endpoint              | Description            |
|--------|-----------------------|------------------------|
| POST   | `/comments`           | Submit a comment       |
| GET    | `/comments`           | List all comments      |
| GET    | `/tickets`            | List all tickets       |
| GET    | `/tickets/{ticketId}` | Get one ticket, or 404 |

```sh
curl -X POST localhost:8080/comments \
  -H "Content-Type: application/json" \
  -d '{"text": "I was charged twice for my subscription this month"}'
```

The text must be 1 to 2000 characters, or the request gets a 400. The POST returns
the saved comment with status 201. If the model decides it is a ticket, the
ticket shows up in `/tickets`:

```json
{
  "id": 1,
  "commentId": 1,
  "title": "Double charge for subscription",
  "category": "billing",
  "priority": "high",
  "summary": "The user was charged twice for their subscription this month."
}
```

## How it works

`CommentService` saves the comment first, then asks the model about it. A ticket
is stored only when the model says the comment is a ticket and fills in every
field. If the call fails or the reply can't be parsed, the comment is kept and
the error is logged. Submitting a comment never fails because of the AI.

The model is `openai/gpt-oss-20b`, called through the Hugging Face Inference
Providers router (`https://router.huggingface.co/v1`, an OpenAI-compatible chat
API). It reliably answers with the JSON the prompt asks for. To try another chat
model, change `huggingface.model` in `src/main/resources/application.properties`.

Data is stored in `./data/tickets.mv.db`, so it is kept after a restart. Delete
the `data` folder to start over.

## Tests

```sh
./mvnw test
```

The tests use an in-memory H2 database and never call Hugging Face.
`HuggingFaceClientTest` runs the client against a mocked HTTP server, and
`TicketFlowTest` runs the full path from POST to ticket with a mocked `AiClient`.

## Project layout

```
src/main/java/com/example/tickets/
  CommentController, TicketController   REST endpoints
  CommentService                        saves a comment, creates a ticket if needed
  AiClient, HuggingFaceClient           model call and reply parsing
  CommentRepository, TicketRepository   JDBC access to H2
src/main/resources/
  schema.sql                            tables
  static/                               web page
```
