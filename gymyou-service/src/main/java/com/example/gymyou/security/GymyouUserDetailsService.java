package com.example.gymyou.security;

import com.example.gymyou.entity.UserEntity;
import com.example.gymyou.logging.TransactionContext;
import com.example.gymyou.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class GymyouUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity userEntity = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("txId={} [GymyouUserDetailsService] User not found: {}",
                            TransactionContext.getTransactionId(), username);
                    return new UsernameNotFoundException(String.format("User not found: %s", username));
                });
        return User.builder()
                .username(userEntity.getUsername())
                .password(userEntity.getPassword())
                .authorities("ROLE_USER")
                .disabled(!userEntity.isActive())
                .build();
    }
}
