package com.xinshi.service;

import com.xinshi.entity.Follow;
import com.xinshi.entity.User;
import com.xinshi.repository.FollowRepository;
import com.xinshi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FollowService {

    @Autowired
    private FollowRepository followRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Transactional
    public void follow(Long followingId) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("User not authenticated");
        }
        
        if (currentUser.getId().equals(followingId)) {
            throw new RuntimeException("Cannot follow yourself");
        }
        
        if (followRepository.existsByFollowerIdAndFollowingId(currentUser.getId(), followingId)) {
            throw new RuntimeException("Already following this user");
        }
        
        Follow follow = new Follow();
        follow.setFollowerId(currentUser.getId());
        follow.setFollowingId(followingId);
        followRepository.save(follow);
    }

    @Transactional
    public void unfollow(Long followingId) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("User not authenticated");
        }
        
        followRepository.deleteByFollowerIdAndFollowingId(currentUser.getId(), followingId);
    }

    public boolean isFollowing(Long followingId) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return false;
        }
        return followRepository.existsByFollowerIdAndFollowingId(currentUser.getId(), followingId);
    }

    public List<User> getFollowing() {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("User not authenticated");
        }
        
        List<Long> followingIds = followRepository.findFollowingIdsByFollowerId(currentUser.getId());
        return userRepository.findByIds(followingIds);
    }

    public List<User> getFollowers() {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("User not authenticated");
        }
        
        List<Long> followerIds = followRepository.findFollowerIdsByFollowingId(currentUser.getId());
        return userRepository.findByIds(followerIds);
    }

    public List<User> getFollowingByUserId(Long userId) {
        List<Long> followingIds = followRepository.findFollowingIdsByFollowerId(userId);
        return userRepository.findByIds(followingIds);
    }

    public List<User> getFollowersByUserId(Long userId) {
        List<Long> followerIds = followRepository.findFollowerIdsByFollowingId(userId);
        return userRepository.findByIds(followerIds);
    }

    public long getFollowingCount() {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return 0;
        }
        return followRepository.countByFollowerId(currentUser.getId());
    }

    public long getFollowerCount() {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return 0;
        }
        return followRepository.countByFollowingId(currentUser.getId());
    }

    public List<Long> getFollowingIds(Long userId) {
        return followRepository.findFollowingIdsByFollowerId(userId);
    }
}
