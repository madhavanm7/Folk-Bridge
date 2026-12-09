package com.folkbridge.performer.entity;

import com.folkbridge.auth.entity.User;
import com.folkbridge.artform.entity.ArtForm;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Performer profile, linked one-to-one to a {@link User} with role PERFORMER.
 */
@Entity
@Table(name = "performers")
public class Performer {

    public enum Type {
        INDIVIDUAL, GROUP
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(columnDefinition = "BIGINT UNSIGNED")
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;

    @NotBlank
    @Column(nullable = false, length = 200)
    private String displayName;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Type type;

    @NotNull
    @Min(1)
    @Column(nullable = false)
    private Integer groupSize;

    @NotNull
    @Min(0)
    @Column(nullable = false)
    private Integer experienceYears;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String district;

    @NotNull
    @DecimalMin("-90") @DecimalMax("90")
    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal latitude;

    @NotNull
    @DecimalMin("-180") @DecimalMax("180")
    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal longitude;

    @Column(length = 2000)
    private String bio;

    @Column(length = 50)
    private String phone;

    @Column(length = 500)
    private String profileImageUrl;

    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @ManyToMany
    @JoinTable(
            name = "performer_art_forms",
            joinColumns = @JoinColumn(name = "performer_id"),
            inverseJoinColumns = @JoinColumn(name = "art_form_id")
    )
    private Set<ArtForm> artForms = new HashSet<>();

    public Performer() {
    }

    public Performer(User user, String displayName, Type type, Integer groupSize,
                     Integer experienceYears, String district, BigDecimal latitude, BigDecimal longitude) {
        this.user = user;
        this.displayName = displayName;
        this.type = type;
        this.groupSize = groupSize;
        this.experienceYears = experienceYears;
        this.district = district;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
    public Integer getGroupSize() { return groupSize; }
    public void setGroupSize(Integer groupSize) { this.groupSize = groupSize; }
    public Integer getExperienceYears() { return experienceYears; }
    public void setExperienceYears(Integer experienceYears) { this.experienceYears = experienceYears; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getProfileImageUrl() { return profileImageUrl; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public Set<ArtForm> getArtForms() { return artForms; }
    public void setArtForms(Set<ArtForm> artForms) { this.artForms = artForms; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Performer that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
