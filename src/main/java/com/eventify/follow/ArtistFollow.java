package com.eventify.follow;

import com.eventify.event.Artist;
import com.eventify.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

@Entity
@Table(name = "artist_follows", uniqueConstraints = @UniqueConstraint(columnNames = {"follower_id", "artist_id"}))
public class ArtistFollow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "follower_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User follower;

    @ManyToOne(optional = false)
    @JoinColumn(name = "artist_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Artist artist;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected ArtistFollow() {
    }

    public ArtistFollow(User follower, Artist artist, LocalDateTime createdAt) {
        this.follower = follower;
        this.artist = artist;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public User getFollower() {
        return follower;
    }

    public Artist getArtist() {
        return artist;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
