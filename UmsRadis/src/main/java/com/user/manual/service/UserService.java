package com.user.manual.service;

import com.user.manual.entity.User;
import com.user.manual.radis.RedisCacheService;
import com.user.manual.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RedisCacheService redisCacheService;

    private static final String USER_LIST_KEY = "users:list";
    private static final String USER_DETAIL_KEY = "users:detail:";

    // Get All Users (with caching)
    public List<User> getAllUsers() {
        List<User> users = (List<User>) redisCacheService.getCache(USER_LIST_KEY);

        if (users != null) {
            System.out.println("Returning from cache");
            return users;
        }

        System.out.println("Fetching from database");
        users = userRepository.findAll();
        redisCacheService.setCache(USER_LIST_KEY, users, 10); // cache for 10 min
        return users;
    }

    // Get Single User (with caching)
    public User getUserById(Long id) {
        String cacheKey = USER_DETAIL_KEY + id;
        User user = (User) redisCacheService.getCache(cacheKey);

        if (user != null) {
            System.out.println("Returning user from cache");
            return user;
        }

        System.out.println("Fetching user from database");
        user = userRepository.findById(id).orElse(null);

        if (user != null) {
            redisCacheService.setCache(cacheKey, user, 10);
        }

        return user;
    }

    // Add New User (invalidate user list cache)
    public User createUser(User user) {
        User saved = userRepository.save(user);
        redisCacheService.deleteCache(USER_LIST_KEY);
        return saved;
    }

    // Update User (invalidate both list & detail)
    public User updateUser(Long id, User updatedUser) {
        Optional<User> existing = userRepository.findById(id);
        if (existing.isPresent()) {
            User user = existing.get();
            user.setName(updatedUser.getName());
            user.setEmail(updatedUser.getEmail());
            User saved = userRepository.save(user);

            redisCacheService.deleteCache(USER_LIST_KEY);
            redisCacheService.deleteCache(USER_DETAIL_KEY + id);

            return saved;
        }
        return null;
    }

    // Delete User (invalidate both list & detail)
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
        redisCacheService.deleteCache(USER_LIST_KEY);
        redisCacheService.deleteCache(USER_DETAIL_KEY + id);
    }
}
