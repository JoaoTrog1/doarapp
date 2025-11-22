package doar.app.message.api;

import doar.app.message.api.dto.MessageDTO;
import doar.app.message.service.MessageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("offer-messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping("/{roomId}/messages")
    public ResponseEntity<Page<MessageDTO>> getMessages(
            @PathVariable UUID roomId,
            @PageableDefault(size = 20, sort = "sentAt", direction = org.springframework.data.domain.Sort.Direction.DESC)
            Pageable pageable
    ) {
        Page<MessageDTO> response = messageService.getMessagesByRoomId(roomId, pageable);
        return ResponseEntity.ok(response);
    }

}
