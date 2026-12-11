package io.github.ysh011130.aboutjpa.repository;

import io.github.ysh011130.aboutjpa.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByDiscordId(String discordId);
}
