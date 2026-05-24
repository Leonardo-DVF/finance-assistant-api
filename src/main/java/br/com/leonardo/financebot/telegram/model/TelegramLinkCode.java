package br.com.leonardo.financebot.telegram.model;

import br.com.leonardo.financebot.user.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "telegram_link_codes")
public class TelegramLinkCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 6)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private Boolean used;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public TelegramLinkCode(String code, User user, Instant expiresAt) {
        this.code = code;
        this.user = user;
        this.expiresAt = expiresAt;
        this.used = false;
    }

    @PrePersist
    public void prePersist() {
        this.createdAt = Instant.now();
    }
}
