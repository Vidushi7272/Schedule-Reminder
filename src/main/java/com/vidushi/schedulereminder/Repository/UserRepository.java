package com.vidushi.schedulereminder.Repository;

import com.vidushi.schedulereminder.Module.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User,Long> {
    boolean existsByEmail(String email);
}
