package com.example.trading.controllers;

import com.example.trading.model.Trade;
import com.example.trading.service.TradeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/trades")
@RequiredArgsConstructor
public class TradeController {

    private final TradeService tradeService;

    // Execute a trade (BUY / SELL)
    @PostMapping("/execute")
    public ResponseEntity<?> executeTrade(@RequestHeader("Authorization") String authHeader,
                                          @RequestBody Map<String, String> request) {

        String token = authHeader.replace("Bearer ", "");
        String username = tradeService.getUsernameFromToken(token);

        String stockSymbol = request.get("stockSymbol");
        int quantity = Integer.parseInt(request.get("quantity"));
        double price = Double.parseDouble(request.get("price"));
        String type = request.get("type");

        Trade trade = tradeService.executeTrade(username, stockSymbol, quantity, price, type);
        return ResponseEntity.ok(trade);
    }

    // Get all trades of current user
    @GetMapping("/portfolio")
    public ResponseEntity<List<Trade>> getPortfolio(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        String username = tradeService.getUsernameFromToken(token);
        List<Trade> trades = tradeService.getUserTrades(username);
        return ResponseEntity.ok(trades);
    }
}
