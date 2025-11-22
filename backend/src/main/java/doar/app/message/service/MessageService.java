package doar.app.message.service;

import doar.app.message.api.MessageMapper;
import doar.app.message.api.dto.MessageDTO;
import doar.app.message.domain.Message;
import doar.app.message.domain.MessageRepository;
import doar.app.offerrequest.domain.OfferRequestRepository;
import doar.app.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service @RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;
    private final OfferRequestRepository offerRequestRepository;
    private final MessageMapper messageMapper;

    @Transactional(readOnly = true)
    public Page<MessageDTO> getMessagesByRoomId(UUID offerRequestId, Pageable pageable) {
        if(!offerRequestRepository.existsById(offerRequestId)){
            throw new ResourceNotFoundException("Offer request not found");
        }
        return messageRepository.findByOfferRequest_IdOrderBySentAtDesc(offerRequestId, pageable).map(messageMapper::toDto);
    }
}
