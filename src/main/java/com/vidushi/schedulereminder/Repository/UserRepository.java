
package com.vidushi.schedulereminder.Repository;

import com.vidushi.schedulereminder.Module.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    boolean existsByIdAndEnabledTrue(Long id);
}
