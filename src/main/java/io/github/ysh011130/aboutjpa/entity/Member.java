package io.github.ysh011130.aboutjpa.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String discordId;

    @Column(nullable = false, length = 50)
    private String discordName;

    @Column(length = 30)
    private String gameNickname;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MemberStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public Member(String discordId, String discordName) {
        this.discordId = discordId;
        this.discordName = discordName;
        this.role = Role.USER;
        this.status = MemberStatus.ACTIVE;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public void changeGameNickname(String gameNickname) {
        this.gameNickname = gameNickname;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateDiscordName(String discordName) {
        this.discordName = discordName;
        this.updatedAt = LocalDateTime.now();
    }

    public void promoteToSeller() {
        this.role = Role.SELLER;
        this.updatedAt = LocalDateTime.now();
    }

    public void ban() {
        this.status = MemberStatus.BANNED;
        this.updatedAt = LocalDateTime.now();
    }
}
