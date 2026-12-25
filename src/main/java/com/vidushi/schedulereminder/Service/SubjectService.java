
package com.vidushi.schedulereminder.Service;

import com.vidushi.schedulereminder.DTO.SubjectResponseDTO;
import com.vidushi.schedulereminder.Module.Subject;
import com.vidushi.schedulereminder.Module.User;
import com.vidushi.schedulereminder.Repository.SubjectRepo;
import com.vidushi.schedulereminder.Repository.UserRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SubjectService {

    private final SubjectRepo repo;
    private final UserRepository userRepo;

    public SubjectService(SubjectRepo repo, UserRepository userRepo) {
        this.repo = repo;
        this.userRepo = userRepo;
    }

    private SubjectResponseDTO convertToDTO(Subject subject) {
        return new SubjectResponseDTO(
                subject.getId(),
                subject.getTitle(),
                subject.getColor()
        );
    }

    public SubjectResponseDTO addNew(Subject s, Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        s.setUser(user);
        Subject saved = repo.save(s);

        return convertToDTO(saved);
    }

    @Transactional
    public void deleteAll(Long userId) {
        repo.deleteAllByUser_Id(userId);
    }

    public void delete(Long id, Long userId) {
        Subject subject = repo.findByIdAndUser_Id(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("Subject not found"));

        repo.delete(subject);
    }

    public List<SubjectResponseDTO> view(Long userId) {
        return repo.findAllByUser_Id(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public SubjectResponseDTO edit(Subject s, Long id, Long userId) {
        Subject subject = repo.findByIdAndUser_Id(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("Subject not found"));

        subject.setTitle(s.getTitle());
        subject.setColor(s.getColor());

        Subject updated = repo.save(subject);

        return convertToDTO(updated);
    }
}
