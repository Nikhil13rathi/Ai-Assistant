package com.nikhil.enterpriseai.chat;
import com.nikhil.enterpriseai.orchestration.ChatService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/chat")
public class ChatController {
  private final ChatService chatService;
  public ChatController(ChatService chatService) { this.chatService = chatService; }
  @PostMapping public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
    return chatService.ask(request.question());
  }
}
