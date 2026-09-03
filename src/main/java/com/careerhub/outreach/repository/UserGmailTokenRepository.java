package com.careerhub.outreach.repository;

import com.careerhub.entity.User;
import com.careerhub.outreach.entity.UserGmailToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserGmailTokenRepository extends JpaRepository<UserGmailToken, Long> {

    @Query("SELECT t FROM UserGmailToken t WHERE t.user.id = :userId")
    Optional<UserGmailToken> findByUserId(@Param("userId") Long userId);

    Optional<UserGmailToken> findByUser(User user);
}
