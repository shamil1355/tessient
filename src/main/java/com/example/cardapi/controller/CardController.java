package com.example.cardapi.controller;

import com.example.cardapi.dto.TransactionRequest;
import com.example.cardapi.entity.Card;
import com.example.cardapi.entity.Transaction;
import com.example.cardapi.service.CardService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Card create(@RequestBody Card card) {
        return cardService.create(card);
    }

    @PutMapping("/{id}")
    public Card update(@PathVariable Long id, @RequestBody Card card) {
        return cardService.update(id, card);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        cardService.delete(id);
    }

    @GetMapping("/{id}")
    public Card get(@PathVariable Long id) {
        return cardService.get(id);
    }

    @GetMapping
    public List<Card> listAll() {
        return cardService.listAll();
    }

    @PatchMapping("/{id}")
    public Card patch(@PathVariable Long id, @RequestBody Card card) {
        return cardService.patch(id, card);
    }

    @GetMapping("/search")
    public List<Card> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String city
    ) {
        return cardService.search(name, email, country, city);
    }

    @PostMapping("/transaction")
    public Map<String, String> doTransaction(@RequestBody TransactionRequest transactionRequest) {
        String result = cardService.processTransaction(transactionRequest.id(), transactionRequest.amount());
        return Map.of("message", result);
    }

    @GetMapping("/transaction")
    public List<Transaction> getTransactions() {
        return cardService.getTransactions();
    }
}
