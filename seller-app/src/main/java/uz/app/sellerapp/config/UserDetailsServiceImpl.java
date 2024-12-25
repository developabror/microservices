package uz.app.sellerapp.config;


import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import uz.app.sellerapp.entity.User;
import uz.app.sellerapp.repository.UserRepository;

import java.util.HashMap;
import java.util.Map;

@Component
public class UserDetailsServiceImpl implements UserDetailsService {
    final UserRepository userRepository;

    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    Map<String, User> users= new HashMap<>();

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if(!users.containsKey(username)){
            User user = userRepository.findByUsername(username).orElseThrow();
            users.put(username, user);
        }
        return users.get(username);
    }
}
