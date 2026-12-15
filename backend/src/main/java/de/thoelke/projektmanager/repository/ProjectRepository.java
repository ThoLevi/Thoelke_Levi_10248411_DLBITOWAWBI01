package de.thoelke.projektmanager.repository;

import de.thoelke.projektmanager.model.Project;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByMandantId(Long mandantId);

    List<Project> findByMembersId(Long userId);
}
