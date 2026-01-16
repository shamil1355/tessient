package com.example.cardapi.service;

import com.example.cardapi.entity.Card;
import com.example.cardapi.entity.Transaction;
import com.example.cardapi.repository.CardRepository;
import com.example.cardapi.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CardService {

    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    private final RestTemplate restTemplate;

    @Value("${webhook.url}")
    private String webhookUrl;

    public CardService(CardRepository cardRepository, TransactionRepository transactionRepository, RestTemplate restTemplate) {
        this.cardRepository = cardRepository;
        this.transactionRepository = transactionRepository;
        this.restTemplate = restTemplate;
    }

    public Card create(Card card) {
        return cardRepository.save(card);
    }

    public Card update(Long id, Card card) {
        Card existing = cardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Card not found with id: " + id));

        existing.setName(card.getName());
        existing.setCity(card.getCity());
        existing.setPin(card.getPin());
        existing.setCountry(card.getCountry());
        existing.setPhoneNumber(card.getPhoneNumber());
        existing.setEmail(card.getEmail());

        return cardRepository.save(existing);
    }

    public List<Card> search(String name, String email, String country, String city) {
        return cardRepository.findByCriteria(name, email, country, city);
    }

    public String processTransaction(Long cardId, Double amount) {
        cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found with id: " + cardId));

        if (isSuspiciousActivity(cardId, amount)) {
            String status = "DECLINED due to suspicious activity";
            saveTransaction(cardId, amount, status);
            return status;
        }

        String status;
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("cardId", cardId);
            requestBody.put("amount", amount);

            ResponseEntity<String> response = restTemplate.postForEntity(webhookUrl, requestBody, String.class);
            status = response.getStatusCode() == HttpStatus.OK ? "SUCCESS" : "FAILED";
        } catch (Exception e) {
            status = "FAILED (" + e.getMessage() + ")";
        }

        saveTransaction(cardId, amount, status);
        return status;
    }

    private boolean isSuspiciousActivity(Long cardId, Double amount) {
        List<Transaction> recentTransactions = transactionRepository.findTop5ByCardIdOrderByTransactionDateDesc(cardId);
        if (recentTransactions.size() < 5) {
            return false;
        }

        LocalDateTime tenMinutesAgo = LocalDateTime.now().minusMinutes(10);
        boolean allRecent = recentTransactions.get(4).getTransactionDate().isAfter(tenMinutesAgo);
        boolean allSameAmount = recentTransactions.stream().allMatch(t -> t.getAmount().equals(amount));

        return allRecent && allSameAmount;
    }

    private void saveTransaction(Long cardId, Double amount, String status) {
        Transaction transaction = new Transaction();
        transaction.setCardId(cardId);
        transaction.setAmount(amount);
        transaction.setStatus(status);
        transaction.setTransactionDate(LocalDateTime.now());
        transactionRepository.save(transaction);
    }

    public List<Transaction> getTransactions() {
        return transactionRepository.findAll();
    }

    public void delete(Long id) {
        cardRepository.deleteById(id);
    }



    public Card get(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Card not found with id: " + id));
    }

    public List<Card> listAll() {
        return cardRepository.findAll();
    }

    public Card patch(Long id, Card partialCard) {
        Card existing = cardRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Card not found with id: " + id));

        if (partialCard.getName() != null) existing.setName(partialCard.getName());
        if (partialCard.getCity() != null) existing.setCity(partialCard.getCity());
        if (partialCard.getPin() != null) existing.setPin(partialCard.getPin());
        if (partialCard.getCountry() != null) existing.setCountry(partialCard.getCountry());
        if (partialCard.getPhoneNumber() != null) existing.setPhoneNumber(partialCard.getPhoneNumber());
        if (partialCard.getEmail() != null) existing.setEmail(partialCard.getEmail());

        return cardRepository.save(existing);
    }
}
