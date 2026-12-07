
# Technical Task: AI-Powered Comment-to-Ticket System

## Requirements

The solution must:

- Allow users to submit and view comments.
- Automatically analyze each comment using the Hugging Face Inference API.
- Determine whether a comment should be converted into a ticket.
- If a comment becomes a ticket, generate and store:
  - **Title**
  - **Category:** bug / feature / billing / account / other
  - **Priority:** low / medium / high
  - **Short summary**
- Store comments and tickets in memory or an embedded database such as H2.

## Backend Implementation

Create a RESTful API using **Java and Spring Boot**.

### Suggested endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/comments` | Submit a new comment |
| GET | `/comments` | Retrieve all comments |
| GET | `/tickets` | Retrieve all created tickets |
| GET | `/tickets/{ticketId}` | Retrieve a specific ticket |

## Hugging Face AI Integration

Use one Hugging Face model via the Inference API.

### Suggested models

- `google/flan-t5-base`
- `mistralai/Mistral-7B-Instruct`
- `tiiuae/falcon-7b-instruct`

Candidates are free to use any other Hugging Face model they believe is better suited to the task.

## Optional Bonus

- Create a simple UI to submit comments and view tickets.
- Deploy the application to any public platform.

## Expected Submission

- GitHub repository containing the source code.
- `README.md` with setup and installation instructions.
- Optional deployed application URL.

Please send the completed technical task back by email.

## Useful Links

- [Hugging Face Inference API](https://huggingface.co/inference-api)
- [Baeldung – Getting Started with Spring Boot](https://www.baeldung.com/spring-boot-start)
- [H2 Database](https://www.h2database.com/)
- [Docker – Getting Started](https://docs.docker.com/get-started/)
- [Google Cloud Free Tier](https://cloud.google.com/free)
