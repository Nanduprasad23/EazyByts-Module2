package com.example.trading.service;

import com.example.trading.model.Trade;
import com.example.trading.model.User;
import com.example.trading.repository.TradeRepository;
import com.example.trading.repository.UserRepository;
import com.example.trading.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TradeService {

    private final TradeRepository tradeRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    // ✅ Execute a trade (BUY or SELL)
    public Trade executeTrade(String username, String stockSymbol, int quantity, double price, String type) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        double total = price * quantity;

        if (type.equalsIgnoreCase("BUY")) {
            if (user.getBalance() < total) {
                throw new RuntimeException("Insufficient balance");
            }
            user.setBalance(user.getBalance() - total);
        } else if (type.equalsIgnoreCase("SELL")) {
            user.setBalance(user.getBalance() + total);
        } else {
            throw new RuntimeException("Invalid trade type");
        }

        Trade trade = Trade.builder()
                .user(user)
                .stockSymbol(stockSymbol)
                .quantity(quantity)
                .price(price)
                .type(type.toUpperCase())
                .tradeTime(LocalDateTime.now())
                .build();

        userRepository.save(user); // update user balance
        return tradeRepository.save(trade);
    }

    // ✅ Get all trades of a specific user
    public List<Trade> getUserTrades(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return tradeRepository.findByUser(user);
    }

    // ✅ Extract username from JWT token
    public String getUsernameFromToken(String token) {
        return jwtService.extractUsername(token);
    }

    // ✅ Get dashboard data (balance + trades)
    public Map<String, Object> getDashboardData(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Trade> trades = tradeRepository.findByUser(user);

        return Map.of(
                "username", user.getUsername(),
                "balance", user.getBalance(),
                "trades", trades
        );
    }
}
