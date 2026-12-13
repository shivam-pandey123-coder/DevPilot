package DevPilot.backend.repository;

import DevPilot.backend.entites.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RepositoryRepoSitory extends JpaRepository<Repository, UUID> {
    List<Repository> findByUserIdOrderByNameAsc(UUID userId);

    Optional<Repository> findByIdAndUserId(UUID id, UUID userId);
    Optional<Repository> findByUserIdAndGithubRepoId(UUID userId, Long githubRepoId);

}
