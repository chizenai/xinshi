package com.xinshi.service;

import com.xinshi.dto.ThoughtRequest;
import com.xinshi.entity.Thought;
import com.xinshi.entity.User;
import com.xinshi.repository.ThoughtRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ThoughtService {

    @Autowired
    private ThoughtRepository thoughtRepository;

    @Autowired
    private UserService userService;

    public Thought createThought(ThoughtRequest request) {
        User user = userService.getCurrentUser();
        if (user == null) {
            throw new RuntimeException("User not authenticated");
        }

        Thought thought = new Thought();
        thought.setContent(request.getContent());
        thought.setCategory(request.getCategory());
        thought.setIsAnonymous(request.getIsAnonymous() != null ? request.getIsAnonymous() : false);
        thought.setUser(user);
        thought.setLikeCount(0);
        thought.setCommentCount(0);

        return thoughtRepository.save(thought);
    }

    public Page<Thought> getAllThoughts(Pageable pageable) {
        return thoughtRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    public Page<Thought> getThoughtsByCategory(String category, Pageable pageable) {
        return thoughtRepository.findByCategoryOrderByCreatedAtDesc(category, pageable);
    }

    public List<Thought> getThoughtsByCurrentUser() {
        User user = userService.getCurrentUser();
        if (user == null) {
            throw new RuntimeException("User not authenticated");
        }
        return thoughtRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    public Thought getThoughtById(Long id) {
        return thoughtRepository.findById(id).orElseThrow(() -> new RuntimeException("Thought not found"));
    }

    public Thought getRandomThought() {
        return thoughtRepository.findRandomThought();
    }

    public Thought getRandomThoughtExcludingCurrentUser() {
        User user = userService.getCurrentUser();
        if (user == null) {
            return thoughtRepository.findRandomThought();
        }
        Thought randomThought = thoughtRepository.findRandomThought();
        if (randomThought != null && !randomThought.getUser().getId().equals(user.getId())) {
            return randomThought;
        }
        return thoughtRepository.findRandomThoughtExcludingId(randomThought != null ? randomThought.getId() : 0L);
    }

    @Transactional
    public void deleteThought(Long id) {
        Thought thought = getThoughtById(id);
        User user = userService.getCurrentUser();
        if (user == null || !thought.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Not authorized to delete this thought");
        }
        thoughtRepository.delete(thought);
    }

    @Transactional
    public void incrementLikeCount(Long thoughtId) {
        Thought thought = getThoughtById(thoughtId);
        thought.setLikeCount(thought.getLikeCount() + 1);
        thoughtRepository.save(thought);
    }

    @Transactional
    public void decrementLikeCount(Long thoughtId) {
        Thought thought = getThoughtById(thoughtId);
        if (thought.getLikeCount() > 0) {
            thought.setLikeCount(thought.getLikeCount() - 1);
            thoughtRepository.save(thought);
        }
    }

    @Transactional
    public void incrementCommentCount(Long thoughtId) {
        Thought thought = getThoughtById(thoughtId);
        thought.setCommentCount(thought.getCommentCount() + 1);
        thoughtRepository.save(thought);
    }
}
