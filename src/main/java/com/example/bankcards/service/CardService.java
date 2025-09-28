package com.example.bankcards.service;

import com.example.bankcards.dto.BalanceFillRequest;
import com.example.bankcards.dto.CardDto;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.dto.StatusUpdateRequest;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.UserDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.enums.CardStatus;
import com.example.bankcards.entity.model.CardFilterModel;
import com.example.bankcards.exeption.BalanceNotCorrected;
import com.example.bankcards.exeption.CardNotFoundException;
import com.example.bankcards.exeption.OperationNotAllowedException;
import com.example.bankcards.mapper.CardMapper;
import com.example.bankcards.mapper.UserMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.specification.CardSpecification;
import com.example.bankcards.util.CardNumberUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static com.example.bankcards.entity.enums.CardStatus.NEED_BLOCKED;

@Service
@RequiredArgsConstructor
@Slf4j
public class CardService {

    private final CardRepository cardRepository;
    private final CardNumberUtil cardNumberUtil;
    private final UserService userService;
    private final UserMapper userMapper;
    private final CardMapper cardMapper;
    private final SecurityService securityService;

    public Page<Card> filterByUser(CardFilterModel filterModel) {
        UserDto userDto = userService.findById(securityService.getCurrentUserId());
        filterModel.setUser(userMapper.toEntity(userDto));
        return filter(filterModel);
    }

    public Page<Card> filterByAdmin(CardFilterModel filterModel) {
        if (!userService.isAdmin(securityService.getCurrentUserId())) {
            throw new OperationNotAllowedException("You dont have role ADMIN");
        }
        return filter(filterModel);
    }

    private Page<Card> filter(CardFilterModel filterModel) {
        return cardRepository.findAll(
                CardSpecification.withFilter(filterModel),
                filterModel.getPage().toPageRequest()
        );
    }

    public CardDto findById(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException("Card not found"));
        return cardMapper.toDto(card);
    }

    @Transactional
    public CardDto create(CreateCardRequest cardDto) {
        UserDto currentUser = userService.findById(securityService.getCurrentUserId());

        Card card = new Card();
        card.setUser(userMapper.toEntity(currentUser));
        card.setCardHolder(currentUser.getLastName().toUpperCase());
        card.setExpiryDate(LocalDate.now().plusYears(5));
        card.setBalance(cardDto.getBalance());
        card.setStatus(CardStatus.NEW);
        String cardNumber = cardNumberUtil.generateCardNumber();
        card.setCardNumber(cardNumberUtil.maskCardNumber(cardNumber));

        Card savedCard = cardRepository.save(card);
        log.info("IN create card {}  by username: {}", card, currentUser.getUsername());

        return cardMapper.toDto(savedCard);
    }


    @Transactional
    public void updateStatusNeedBlocked(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException("Card not found"));
        card.setStatus(NEED_BLOCKED);
        log.info("IN update status need blocked card {}", card);

        cardRepository.save(card);
    }

    @Transactional
    public void updateBalance(BalanceFillRequest request) {
        Card card = cardRepository.findById(request.cardId())
                .orElseThrow(() -> new CardNotFoundException("Card not found"));
        if (CardStatus.ACTIVE != card.getStatus()) {
            throw new OperationNotAllowedException("You dont have status ACTIVE.");
        }
        BigDecimal currentBalance = card.getBalance();
        card.setBalance(currentBalance.add(request.balance()));
        log.info("IN update balance card {}", card);

        cardRepository.save(card);
    }

    @Transactional
    public void updateStatus(StatusUpdateRequest request) {
        Card card = cardRepository.findById(request.cardId())
                .orElseThrow(() -> new CardNotFoundException("Card not found"));

        if (!card.getUser().getId().equals(request.userId()) &&
            !userService.isAdmin(request.userId())) {
            throw new OperationNotAllowedException("Access denied");
        }

        card.setStatus(request.status());
        log.info("IN update status card {}", card);
        cardRepository.save(card);
    }

    @Transactional
    public void transfer(TransferRequest request) {
        Long currentUserId = securityService.getCurrentUserId();
        Card fromCard = cardRepository.findById(request.getFromCardId())
                .orElseThrow(() -> new CardNotFoundException("Source card not found"));

        Card toCard = cardRepository.findById(request.getToCardId())
                .orElseThrow(() -> new CardNotFoundException("Destination card not found"));

        if (!fromCard.getUser().getId().equals(currentUserId) ||
            !toCard.getUser().getId().equals(currentUserId)) {
            throw new OperationNotAllowedException("Transfer allowed only between own cards");
        }

        if (fromCard.getStatus() != CardStatus.ACTIVE ||
            toCard.getStatus() != CardStatus.ACTIVE) {
            throw new OperationNotAllowedException("Both cards must be active");
        }

        if (fromCard.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BalanceNotCorrected("Balance not correct");
        }

        fromCard.setBalance(fromCard.getBalance().subtract(request.getAmount()));
        toCard.setBalance(toCard.getBalance().add(request.getAmount()));

        log.info("IN transfer money for own personal card");
        cardRepository.saveAll(List.of(fromCard, toCard));
    }

    public void deleteById(Long cardId) {
        if (!cardRepository.existsById(cardId)) {
            throw new CardNotFoundException("Card not found for delete");
        }
        log.info("IN delete card by Id {}", cardId);
        cardRepository.deleteById(cardId);
    }

}