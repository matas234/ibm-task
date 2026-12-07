package com.example.tickets;

import java.util.Optional;

public interface AiClient {

    Optional<TicketAnalysis> analyze(String comment);
}