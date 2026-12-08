package com.rphub.api.entity;

import com.rphub.api.enums.Gender;
import com.rphub.api.enums.StatusCharacter;
import java.time.LocalDate;

import com.rphub.api.exception.CharacterException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

@Entity
@Table(
        name = "characters",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_characters_first_name_last_name",
                columnNames = {"first_name", "last_name"}
        )
)
public class Character extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "first_name", nullable = false, length=20)
    private String firstName;

    @Column(name = "last_name", nullable = false, length=20)
    private String lastName;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    @Column(nullable = false)
    private Integer height;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, insertable = false)
    @Generated(event = EventType.INSERT)
    private StatusCharacter status;

    @Column(name="slot_position", nullable=false, updatable=false)
    private Integer slotPosition;

    @Column(name = "has_staff_tools", nullable = false, insertable = false)
    @Generated(event = EventType.INSERT)
    private Boolean hasStaffTools;

    protected Character() {} // pour Hybernate

    public Character(
            User user, String firstName, String lastName,
            LocalDate dateOfBirth, Gender gender, Integer height,
            Integer slotPosition
    ) {
        this.user = user;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.height = height;
        this.slotPosition = slotPosition;
    }

    public Boolean getHasStaffTools() {
        return hasStaffTools;
    }

    public StatusCharacter getStatus() {
        return status;
    }

    public Integer getHeight() {
        return height;
    }

    public Gender getGender() {
        return gender;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public User getUser() {
        return user;
    }

    public Integer getSlotPosition() {
        return slotPosition;
    }

    public void changeFirstName(String firstName) {
        if(firstName.length() < 2 || firstName.length() > 20) {
            throw new CharacterException("Longueur du prénom non conforme.");
        } else if (this.firstName.equals(firstName)) {
            throw new CharacterException("Ce personnage porte déjà ce prénom.");
        }
        this.firstName = firstName;
    }

    public void changeLastName(String lastName) {
        if(lastName.length() < 2 || lastName.length() > 20) {
            throw new CharacterException("Longueur du nom de famille non conforme.");
        } else if (this.lastName.equals(lastName)) {
            throw new CharacterException("Ce personnage porte déjà ce nom de famille.");
        }
        this.lastName = lastName;
    }

    public void changeHeight(Integer height) {
        if(height < 140 || height > 220) {
            throw new CharacterException("Taille du joueur non conforme.");
        } else if (this.height.equals(height)) {
            throw new CharacterException("Ce personnage mesure déjà cette taille.");
        }
        this.height = height;
    }

    public void changeGender(Gender gender) {
        if(this.gender.equals(gender)) {
            throw new CharacterException("Ce personnage possède déjà ce genre.");
        }
        this.gender = gender;
    }

    public void changeDateOfBirth(LocalDate dateOfBirth) {
        LocalDate today = LocalDate.now();
        LocalDate minBirthDate = today.minusYears(100);
        LocalDate maxBirthDate = today.minusYears(18);
        if(dateOfBirth.isAfter(maxBirthDate) && !dateOfBirth.isBefore(minBirthDate)) {
            throw new CharacterException("Date d'anniversaire invalide.");
        } else if (this.dateOfBirth.equals(dateOfBirth)) {
            throw new CharacterException("Ce personnage a déjà cette date d'anniversaire.");
        }
        this.dateOfBirth = dateOfBirth;
    }

    public void changeStatus(StatusCharacter status) {
        if(this.status.equals(status)) {
            throw new CharacterException("Ce personnage mesure possède déjà ce status.");
        }
        this.status = status;
    }

    public void changeHasStaffTools(Boolean hasStaffTools) {
        if(this.hasStaffTools.equals(hasStaffTools)) {
            throw new CharacterException("L'accès aux outils staff est déjà dans cet état pour ce personnage.");
        }
        this.hasStaffTools = hasStaffTools;
    }

    public void changeSlotPosition(Integer slotPosition) {
        if(slotPosition <= 0) {
            throw new CharacterException("Emplacement invalide.");
        } else if (this.slotPosition.equals(slotPosition)) {
            throw new CharacterException("Le personnage occupe déjà cet emplacement.");
        }
    }

}