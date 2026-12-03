package com.rphub.api.entity;

import com.rphub.api.enums.Role;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;
import java.time.Instant;

@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Column(name="discord_id", unique=true, nullable=false)
    private String discordId;

    @Enumerated(EnumType.STRING)
    @Column(insertable=false, nullable=false)
    @Generated(event = EventType.INSERT)
    private Role role;

    @Column(name="deleted_at")
    private Instant deletedAt;

    protected User() {} // pour Hybernate

    public User(String discordId) {
        this.discordId = discordId;
    }

    public String getDiscordId() {
        return discordId;
    }

    public Role getRole() {
        return role;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public void setDiscordId(String discordId) {
        this.discordId = discordId;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }

}