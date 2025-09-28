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
import com.example.bankcards.util.CardNumberUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.anyList;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT) // Добавьте эту строку
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private CardNumberUtil cardNumberUtil;

    @Mock
    private UserService userService;

    @Mock
    private UserMapper userMapper;

    @Mock
    private CardMapper cardMapper;

    @Mock
    private SecurityService securityService;

    @InjectMocks
    private CardService cardService;

    private final Long CURRENT_USER_ID = 1L;
    private final Long ADMIN_USER_ID = 2L;
    private final Long CARD_ID = 1L;
    private final Long OTHER_USER_CARD_ID = 2L;

    // POSITIVE TESTS

    @Test
    @SuppressWarnings("unchecked")
    void filterByUser_WithValidUser_ReturnsFilteredCards() {
        CardFilterModel filterModel = new CardFilterModel();
        UserDto userDto = new UserDto();
        userDto.setId(CURRENT_USER_ID);
        Card card = new Card();
        Page<Card> expectedPage = new PageImpl<>(List.of(card));

        when(securityService.getCurrentUserId()).thenReturn(CURRENT_USER_ID);
        when(userService.findById(CURRENT_USER_ID)).thenReturn(userDto);
        when(userMapper.toEntity(userDto)).thenReturn(new com.example.bankcards.entity.User());
        when(cardRepository.findAll(any(Specification.class), any(PageRequest.class))).thenReturn(expectedPage);

        Page<Card> result = cardService.filterByUser(filterModel);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(securityService).getCurrentUserId();
        verify(userService).findById(CURRENT_USER_ID);
    }

    @Test
    @SuppressWarnings("unchecked")
    void filterByAdmin_WithAdminUser_ReturnsFilteredCards() {
        CardFilterModel filterModel = new CardFilterModel();
        Card card = new Card();
        Page<Card> expectedPage = new PageImpl<>(List.of(card));

        when(securityService.getCurrentUserId()).thenReturn(ADMIN_USER_ID);
        when(userService.isAdmin(ADMIN_USER_ID)).thenReturn(true);
        when(cardRepository.findAll(any(Specification.class), any(PageRequest.class))).thenReturn(expectedPage);

        Page<Card> result = cardService.filterByAdmin(filterModel);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(userService).isAdmin(ADMIN_USER_ID);
    }

    @Test
    void findById_WithExistingCard_ReturnsCardDto() {
        Card card = new Card();
        card.setId(CARD_ID);
        CardDto expectedDto = new CardDto();
        expectedDto.setId(CARD_ID);

        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(card));
        when(cardMapper.toDto(card)).thenReturn(expectedDto);

        CardDto result = cardService.findById(CARD_ID);

        assertNotNull(result);
        assertEquals(CARD_ID, result.getId());
        verify(cardRepository).findById(CARD_ID);
    }

    @Test
    void create_WithValidRequest_ReturnsCreatedCard() {
        CreateCardRequest request = new CreateCardRequest();
        request.setBalance(new BigDecimal("1000.00"));
        UserDto userDto = new UserDto();
        userDto.setId(CURRENT_USER_ID);
        userDto.setLastName("Smith");

        Card card = new Card();
        card.setId(CARD_ID);
        CardDto expectedDto = new CardDto();
        expectedDto.setId(CARD_ID);

        when(securityService.getCurrentUserId()).thenReturn(CURRENT_USER_ID);
        when(userService.findById(CURRENT_USER_ID)).thenReturn(userDto);
        when(userMapper.toEntity(userDto)).thenReturn(new com.example.bankcards.entity.User());
        when(cardNumberUtil.generateCardNumber()).thenReturn("1234567812345678");
        when(cardNumberUtil.maskCardNumber("1234567812345678")).thenReturn("1234****5678");
        when(cardRepository.save(any(Card.class))).thenReturn(card);
        when(cardMapper.toDto(card)).thenReturn(expectedDto);

        CardDto result = cardService.create(request);

        assertNotNull(result);
        assertEquals(CARD_ID, result.getId());
        verify(cardRepository).save(any(Card.class));
        verify(cardNumberUtil).generateCardNumber();
    }

    @Test
    void updateStatusNeedBlocked_WithExistingCard_UpdatesStatus() {
        Card card = new Card();
        card.setId(CARD_ID);
        card.setStatus(CardStatus.ACTIVE);

        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(card));
        when(cardRepository.save(card)).thenReturn(card);

        cardService.updateStatusNeedBlocked(CARD_ID);

        verify(cardRepository).findById(CARD_ID);
        verify(cardRepository).save(card);
        assertEquals(CardStatus.NEED_BLOCKED, card.getStatus());
    }

    @Test
    void updateBalance_WithValidRequest_UpdatesBalance() {
        BalanceFillRequest request = new BalanceFillRequest(CARD_ID, new BigDecimal("500.00"));
        Card card = new Card();
        card.setId(CARD_ID);
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(new BigDecimal("1000.00"));

        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(card));
        when(cardRepository.save(card)).thenReturn(card);

        cardService.updateBalance(request);

        assertEquals(new BigDecimal("1500.00"), card.getBalance());
        verify(cardRepository).findById(CARD_ID);
        verify(cardRepository).save(card);
    }

    @Test
    void updateStatus_WithOwnerUser_UpdatesStatus() {
        StatusUpdateRequest request = new StatusUpdateRequest(CARD_ID, CURRENT_USER_ID, CardStatus.BLOCKED);
        Card card = new Card();
        card.setId(CARD_ID);
        com.example.bankcards.entity.User user = new com.example.bankcards.entity.User();
        user.setId(CURRENT_USER_ID);
        card.setUser(user);

        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(card));
        when(userService.isAdmin(CURRENT_USER_ID)).thenReturn(false);

        cardService.updateStatus(request);

        assertEquals(CardStatus.BLOCKED, card.getStatus());
        verify(cardRepository).findById(CARD_ID);
        verify(cardRepository).save(card); // verify достаточно, without when
    }

    @Test
    void transfer_WithValidRequest_TransfersMoney() {
        TransferRequest request = new TransferRequest();
        request.setFromCardId(CARD_ID);
        request.setToCardId(OTHER_USER_CARD_ID);
        request.setAmount(new BigDecimal("100.00"));

        Card fromCard = new Card();
        fromCard.setId(CARD_ID);
        fromCard.setBalance(new BigDecimal("500.00"));
        fromCard.setStatus(CardStatus.ACTIVE);

        Card toCard = new Card();
        toCard.setId(OTHER_USER_CARD_ID);
        toCard.setBalance(new BigDecimal("200.00"));
        toCard.setStatus(CardStatus.ACTIVE);

        com.example.bankcards.entity.User user = new com.example.bankcards.entity.User();
        user.setId(CURRENT_USER_ID);
        fromCard.setUser(user);
        toCard.setUser(user);

        when(securityService.getCurrentUserId()).thenReturn(CURRENT_USER_ID);
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(OTHER_USER_CARD_ID)).thenReturn(Optional.of(toCard));
        when(cardRepository.saveAll(anyList())).thenReturn(List.of(fromCard, toCard));

        cardService.transfer(request);

        assertEquals(new BigDecimal("400.00"), fromCard.getBalance());
        assertEquals(new BigDecimal("300.00"), toCard.getBalance());
        verify(cardRepository).saveAll(anyList());
    }

    @Test
    void deleteById_WithExistingCard_DeletesCard() {
        when(cardRepository.existsById(CARD_ID)).thenReturn(true);
        doNothing().when(cardRepository).deleteById(CARD_ID);

        cardService.deleteById(CARD_ID);

        verify(cardRepository).existsById(CARD_ID);
        verify(cardRepository).deleteById(CARD_ID);
    }

    // NEGATIVE TESTS

    @Test
    @SuppressWarnings("unchecked")
    void filterByAdmin_WithNonAdminUser_ThrowsException() {
        CardFilterModel filterModel = new CardFilterModel();

        when(securityService.getCurrentUserId()).thenReturn(CURRENT_USER_ID);
        when(userService.isAdmin(CURRENT_USER_ID)).thenReturn(false);

        OperationNotAllowedException exception = assertThrows(
                OperationNotAllowedException.class,
                () -> cardService.filterByAdmin(filterModel)
        );
        assertEquals("You dont have role ADMIN", exception.getMessage());
    }

    @Test
    void findById_WithNonExistingCard_ThrowsException() {
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.empty());

        CardNotFoundException exception = assertThrows(
                CardNotFoundException.class,
                () -> cardService.findById(CARD_ID)
        );
        assertEquals("Card not found", exception.getMessage());
    }

    @Test
    void updateStatusNeedBlocked_WithNonExistingCard_ThrowsException() {
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.empty());

        CardNotFoundException exception = assertThrows(
                CardNotFoundException.class,
                () -> cardService.updateStatusNeedBlocked(CARD_ID)
        );
        assertEquals("Card not found", exception.getMessage());
    }

    @Test
    void updateBalance_WithNonExistingCard_ThrowsException() {
        BalanceFillRequest request = new BalanceFillRequest(CARD_ID, new BigDecimal("100.00"));
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.empty());

        CardNotFoundException exception = assertThrows(
                CardNotFoundException.class,
                () -> cardService.updateBalance(request)
        );
        assertEquals("Card not found", exception.getMessage());
    }

    @Test
    void updateStatus_WithNonExistingCard_ThrowsException() {
        StatusUpdateRequest request = new StatusUpdateRequest(CARD_ID, CURRENT_USER_ID, CardStatus.BLOCKED);
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.empty());

        CardNotFoundException exception = assertThrows(
                CardNotFoundException.class,
                () -> cardService.updateStatus(request)
        );
        assertEquals("Card not found", exception.getMessage());
    }

    @Test
    void updateStatus_WithUnauthorizedUser_ThrowsException() {
        StatusUpdateRequest request = new StatusUpdateRequest(CARD_ID, CURRENT_USER_ID, CardStatus.BLOCKED);
        Card card = new Card();
        com.example.bankcards.entity.User cardOwner = new com.example.bankcards.entity.User();
        cardOwner.setId(999L);
        card.setUser(cardOwner);

        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(card));
        when(userService.isAdmin(CURRENT_USER_ID)).thenReturn(false);

        OperationNotAllowedException exception = assertThrows(
                OperationNotAllowedException.class,
                () -> cardService.updateStatus(request)
        );
        assertEquals("Access denied", exception.getMessage());
    }

    @Test
    void transfer_WithNonExistingSourceCard_ThrowsException() {
        TransferRequest request = new TransferRequest();
        request.setFromCardId(CARD_ID);
        request.setToCardId(OTHER_USER_CARD_ID);

        when(securityService.getCurrentUserId()).thenReturn(CURRENT_USER_ID);
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.empty());

        CardNotFoundException exception = assertThrows(
                CardNotFoundException.class,
                () -> cardService.transfer(request)
        );
        assertEquals("Source card not found", exception.getMessage());
    }

    @Test
    void transfer_WithNonExistingDestinationCard_ThrowsException() {
        TransferRequest request = new TransferRequest();
        request.setFromCardId(CARD_ID);
        request.setToCardId(OTHER_USER_CARD_ID);

        Card fromCard = new Card();
        fromCard.setId(CARD_ID);
        com.example.bankcards.entity.User user = new com.example.bankcards.entity.User();
        user.setId(CURRENT_USER_ID);
        fromCard.setUser(user);

        when(securityService.getCurrentUserId()).thenReturn(CURRENT_USER_ID);
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(OTHER_USER_CARD_ID)).thenReturn(Optional.empty());

        CardNotFoundException exception = assertThrows(
                CardNotFoundException.class,
                () -> cardService.transfer(request)
        );
        assertEquals("Destination card not found", exception.getMessage());
    }

    @Test
    void transfer_WithDifferentCardOwner_ThrowsException() {
        TransferRequest request = new TransferRequest();
        request.setFromCardId(CARD_ID);
        request.setToCardId(OTHER_USER_CARD_ID);

        Card fromCard = new Card();
        fromCard.setId(CARD_ID);
        com.example.bankcards.entity.User user1 = new com.example.bankcards.entity.User();
        user1.setId(CURRENT_USER_ID);
        fromCard.setUser(user1);

        Card toCard = new Card();
        toCard.setId(OTHER_USER_CARD_ID);
        com.example.bankcards.entity.User user2 = new com.example.bankcards.entity.User();
        user2.setId(999L); // Different user
        toCard.setUser(user2);

        when(securityService.getCurrentUserId()).thenReturn(CURRENT_USER_ID);
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(OTHER_USER_CARD_ID)).thenReturn(Optional.of(toCard));

        OperationNotAllowedException exception = assertThrows(
                OperationNotAllowedException.class,
                () -> cardService.transfer(request)
        );
        assertEquals("Transfer allowed only between own cards", exception.getMessage());
    }

    @Test
    void transfer_WithInactiveCards_ThrowsException() {
        TransferRequest request = new TransferRequest();
        request.setFromCardId(CARD_ID);
        request.setToCardId(OTHER_USER_CARD_ID);
        request.setAmount(new BigDecimal("100.00"));

        Card fromCard = new Card();
        fromCard.setId(CARD_ID);
        fromCard.setStatus(CardStatus.BLOCKED); // Inactive card

        Card toCard = new Card();
        toCard.setId(OTHER_USER_CARD_ID);
        toCard.setStatus(CardStatus.ACTIVE);

        com.example.bankcards.entity.User user = new com.example.bankcards.entity.User();
        user.setId(CURRENT_USER_ID);
        fromCard.setUser(user);
        toCard.setUser(user);

        when(securityService.getCurrentUserId()).thenReturn(CURRENT_USER_ID);
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(OTHER_USER_CARD_ID)).thenReturn(Optional.of(toCard));

        OperationNotAllowedException exception = assertThrows(
                OperationNotAllowedException.class,
                () -> cardService.transfer(request)
        );
        assertEquals("Both cards must be active", exception.getMessage());
    }

    @Test
    void transfer_WithInsufficientBalance_ThrowsException() {
        TransferRequest request = new TransferRequest();
        request.setFromCardId(CARD_ID);
        request.setToCardId(OTHER_USER_CARD_ID);
        request.setAmount(new BigDecimal("1000.00")); // More than balance

        Card fromCard = new Card();
        fromCard.setId(CARD_ID);
        fromCard.setBalance(new BigDecimal("500.00")); // Only 500 available
        fromCard.setStatus(CardStatus.ACTIVE);

        Card toCard = new Card();
        toCard.setId(OTHER_USER_CARD_ID);
        toCard.setStatus(CardStatus.ACTIVE);

        com.example.bankcards.entity.User user = new com.example.bankcards.entity.User();
        user.setId(CURRENT_USER_ID);
        fromCard.setUser(user);
        toCard.setUser(user);

        when(securityService.getCurrentUserId()).thenReturn(CURRENT_USER_ID);
        when(cardRepository.findById(CARD_ID)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(OTHER_USER_CARD_ID)).thenReturn(Optional.of(toCard));

        BalanceNotCorrected exception = assertThrows(
                BalanceNotCorrected.class,
                () -> cardService.transfer(request)
        );
        assertEquals("Balance not correct", exception.getMessage());
    }

    @Test
    void deleteById_WithNonExistingCard_ThrowsException() {
        when(cardRepository.existsById(CARD_ID)).thenReturn(false);

        CardNotFoundException exception = assertThrows(
                CardNotFoundException.class,
                () -> cardService.deleteById(CARD_ID)
        );
        assertEquals("Card not found for delete", exception.getMessage());
    }
}