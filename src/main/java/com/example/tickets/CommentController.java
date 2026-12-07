package com.example.tickets;

import jakarta.validation.Valid;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/comments")
public class CommentController {

    private final List<Comment> comments = new CopyOnWriteArrayList<>();
    private final AtomicLong lastId = new AtomicLong();

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Comment create(@Valid @RequestBody NewComment request) {
        long id = lastId.incrementAndGet();
        Comment comment = new Comment(id, request.text(), Instant.now());
        comments.add(comment);
        return comment;
    }

    @GetMapping
    public List<Comment> list() {
        return comments;
    }
    
}
