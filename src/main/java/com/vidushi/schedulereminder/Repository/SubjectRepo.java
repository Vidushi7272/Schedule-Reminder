package com.vidushi.schedulereminder.Repository;

import com.vidushi.schedulereminder.Module.Subject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubjectRepo extends JpaRepository<Subject, Long> {

    List<Subject> findAllByUser_Id(Long userId);

    Optional<Subject> findByIdAndUser_Id(Long id, Long userId);

    void deleteAllByUser_Id(Long userId);

    boolean existsByTitleAndUser_Id(String title, Long userId);
    boolean existsByTitleAndUser_IdAndIdNot(
            String title,
            Long userId,
            Long id
    );
}