package com.group.secondmind.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "social_identities",
        uniqueConstraints = @UniqueConstraint(name = "uk_social_provider_subject", columnNames = {"provider", "subject"})
)
public class SocialIdentity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AuthProvider provider;

    @Column(nullable = false, length = 200)
    private String subject;

    protected SocialIdentity() {
    }

    public SocialIdentity(AppUser user, AuthProvider provider, String subject) {
        this.user = user;
        this.provider = provider;
        this.subject = subject;
    }

    public AppUser getUser() {
        return user;
    }

    public AuthProvider getProvider() {
        return provider;
    }

    public String getSubject() {
        return subject;
    }
}
