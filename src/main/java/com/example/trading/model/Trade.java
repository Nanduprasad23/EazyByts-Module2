package com.example.trading.model;



import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "trades")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Trade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String stockSymbol;

    private int quantity;

    private double price;

    private String type; // BUY or SELL

    private LocalDateTime tradeTime;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}

