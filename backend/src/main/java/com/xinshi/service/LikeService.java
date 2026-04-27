package com.xinshi.service;

import com.xinshi.entity.Like;
import com.xinshi.entity.Thought;
import com.xinshi.entity.User;
import com.xinshi.repository.LikeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LikeService {

    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private ThoughtService thoughtService;

    @Autowired
    private UserService userService;

    @Transactional
    public boolean toggleLike(Long thoughtId) {
        User user = userService.getCurrentUser();
        if (user == null) {
            throw new RuntimeException("User not authenticated");
        }

        Thought thought = thoughtService.getThoughtById(thoughtId);

        if (likeRepository.existsByThoughtIdAndUserId(thoughtId, user.getId())) {
            likeRepository.deleteByThoughtIdAndUserId(thoughtId, user.getId());
            thoughtService.decrementLikeCount(thoughtId);
            return false;
        } else {
            Like like = new Like();
            like.setThought(thought);
            like.setUser(user);
            likeRepository.save(like);
            thoughtService.incrementLikeCount(thoughtId);
            return true;
        }
    }

    public boolean isLikedByCurrentUser(Long thoughtId) {
        User user = userService.getCurrentUser();
        if (user == null) {
            return false;
        }
        return likeRepository.existsByThoughtIdAndUserId(thoughtId, user.getId());
    }

    public long getLikeCount(Long thoughtId) {
        return likeRepository.countByThoughtId(thoughtId);
    }
}
