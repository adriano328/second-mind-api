package com.group.secondmind.repository;

import com.group.secondmind.model.AuthProvider;
import com.group.secondmind.model.SocialIdentity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SocialIdentityRepository extends JpaRepository<SocialIdentity, Long> {
    Optional<SocialIdentity> findByProviderAndSubject(AuthProvider provider, String subject);
}
