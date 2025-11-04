package com.user.annotation.service;
import com.user.annotation.entity.User;
import com.user.annotation.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // ✅ Cache all users list
    @Cacheable(value = "usersList")
    public List<User> getAllUsers() {
        System.out.println("💾 Fetching users from DB...");
        return userRepository.findAll();
    }

    // ✅ Cache individual user details
    @Cacheable(value = "userDetails", key = "#id")
    public User getUserById(Long id) {
        System.out.println("💾 Fetching user from DB...");
        return userRepository.findById(id).orElse(null);
    }

    // ✅ Add new user — clear the users list cache
    @CacheEvict(value = "usersList", allEntries = true)
    public User createUser(User user) {
        return userRepository.save(user);
    }

    // ✅ Update user — update single user cache + clear list
    @CachePut(value = "userDetails", key = "#id")
    @CacheEvict(value = "usersList", allEntries = true)
    public User updateUser(Long id, User updatedUser) {
        return userRepository.findById(id)
                .map(user -> {
                    user.setName(updatedUser.getName());
                    user.setEmail(updatedUser.getEmail());
                    return userRepository.save(user);
                })
                .orElse(null);
    }

    // ✅ Delete user — clear both individual & list caches
    @Caching(evict = {
            @CacheEvict(value = "userDetails", key = "#id"),
            @CacheEvict(value = "usersList", allEntries = true)
    })
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}
