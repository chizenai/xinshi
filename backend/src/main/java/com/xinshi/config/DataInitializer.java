package com.xinshi.config;

import com.xinshi.entity.Comment;
import com.xinshi.entity.Like;
import com.xinshi.entity.Thought;
import com.xinshi.entity.User;
import com.xinshi.repository.CommentRepository;
import com.xinshi.repository.LikeRepository;
import com.xinshi.repository.ThoughtRepository;
import com.xinshi.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements ApplicationRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ThoughtRepository thoughtRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        User admin = userRepository.findByUsername("admin").orElse(null);
        if (admin == null) {
            admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setEmail("admin@xinshi.com");
            admin.setBio("系统管理员");
            admin.setRole(User.Role.ADMIN);
            admin.setIsActive(true);
            admin.setCreatedAt(LocalDateTime.now());
            admin.setUpdatedAt(LocalDateTime.now());
            userRepository.save(admin);
            System.out.println("Admin user created with password: 123456");
        } else {
            String testPassword = "123456";
            if (!passwordEncoder.matches(testPassword, admin.getPassword())) {
                admin.setPassword(passwordEncoder.encode(testPassword));
                admin.setRole(User.Role.ADMIN);
                admin.setIsActive(true);
                userRepository.save(admin);
                System.out.println("Admin user password updated to: 123456");
            }
        }
        
        if (userRepository.count() <= 1) {
            User user1 = createUser("小明", "xiaoming@example.com");
            User user2 = createUser("小红", "xiaohong@example.com");
            User user3 = createUser("张三", "zhangsan@example.com");
            User user4 = createUser("李四", "lisi@example.com");
            User user5 = createUser("王五", "wangwu@example.com");

            List<User> users = Arrays.asList(user1, user2, user3, user4, user5);

            createThought(user1, "今天工作好累啊，加班到晚上10点才回家。不过看到路上的路灯，突然觉得生活还是很美好的。虽然辛苦，但每一天都在进步，不是吗？", "工作", false, 15, 3);
            createThought(user2, "今天在图书馆学习了一天，虽然有点累，但是学到了很多新知识。特别是那个难懂的算法，终于搞明白了！学习的过程虽然痛苦，但收获的那一刻真的很开心。", "学习", false, 23, 5);
            createThought(user3, "今天和好朋友吵架了，心里很不舒服。其实事情不大，但就是觉得很委屈。希望明天能好好聊聊，把误会解开。友情真的需要用心去维护。", "社交", false, 12, 7);
            createThought(user4, "今天妈妈做了我最喜欢的红烧肉，味道还是小时候的味道。突然觉得，家人的爱真的是世界上最温暖的东西。不管遇到什么困难，家永远是港湾。", "家庭", false, 31, 8);
            createThought(user5, "暗恋一个人很久了，不知道该不该表白。每天看到他/她的时候，心里总是小鹿乱撞。但是又怕被拒绝，连朋友都做不成。好纠结啊...", "爱情", true, 45, 12);
            createThought(user1, "今天和闺蜜一起去喝咖啡，聊了很多。发现原来每个人都有自己的烦恼。但是能有一个懂你的人，真的很幸福。珍惜身边的每一个朋友。", "友情", false, 18, 4);
            createThought(user2, "今天去公园散步，看到一对老夫妻手牵手散步。突然觉得，最好的爱情就是这样，平平淡淡，相伴一生。希望我老了也能这样。", "生活", false, 28, 6);
            createThought(user3, "工作中遇到了一个很难的问题，困扰了我好几天。今天终于解决了，那种成就感真的无法用语言形容。坚持就是胜利！", "工作", false, 20, 3);
            createThought(user4, "明天就是考试了，心里有点紧张。但是想想自己已经准备了这么久，应该没问题的。给自己加油！相信自己一定可以的！", "学习", false, 16, 4);
            createThought(user5, "最近总是失眠，晚上睡不着，白天没精神。不知道是压力太大还是什么原因。希望能早点调整过来，恢复正常的作息。", "其他", true, 9, 2);
        }
    }

    private User createUser(String username, String email) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode("123456"));
        user.setEmail(email);
        user.setBio("这是一个测试用户");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    private void createThought(User user, String content, String category, boolean isAnonymous, int likeCount, int commentCount) {
        Thought thought = new Thought();
        thought.setContent(content);
        thought.setUser(user);
        thought.setCategory(category);
        thought.setIsAnonymous(isAnonymous);
        thought.setLikeCount(likeCount);
        thought.setCommentCount(commentCount);
        thought.setCreatedAt(LocalDateTime.now().minusDays((long) (Math.random() * 30)));
        thought.setUpdatedAt(LocalDateTime.now());
        thoughtRepository.save(thought);
    }
}
