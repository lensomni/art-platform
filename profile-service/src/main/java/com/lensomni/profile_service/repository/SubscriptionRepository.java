package com.lensomni.profile_service.repository;

import com.lensomni.profile_service.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SubscriptionRepository
        extends JpaRepository<Subscription, Long> {

    Optional<Subscription> findByFollowerIdAndFollowingId(
            Long followerId, Long followingId);

    long countByFollowingId(Long followingId);
    long countByFollowerId(Long followerId);

    void deleteByFollowerIdAndFollowingId(
            Long followerId, Long followingId);
}
