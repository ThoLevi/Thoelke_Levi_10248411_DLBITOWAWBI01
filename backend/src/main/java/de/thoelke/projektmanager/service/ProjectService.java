package de.thoelke.projektmanager.service;

import de.thoelke.projektmanager.dto.Dtos.ProjectRequest;
import de.thoelke.projektmanager.dto.Dtos.ProjectResponse;
import de.thoelke.projektmanager.model.AppUser;
import de.thoelke.projektmanager.model.Project;
import de.thoelke.projektmanager.model.Role;
import de.thoelke.projektmanager.model.TaskStatus;
import de.thoelke.projektmanager.repository.ProjectRepository;
import de.thoelke.projektmanager.repository.TaskRepository;
import de.thoelke.projektmanager.repository.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ProjectService {

    private final ProjectRepository projects;
    private final TaskRepository tasks;
    private final UserRepository users;
    private final UserService userService;

    public ProjectService(ProjectRepository projects, TaskRepository tasks,
                          UserRepository users, UserService userService) {
        this.projects = projects;
        this.tasks = tasks;
        this.users = users;
        this.userService = userService;
    }

    /** Nur Projekte, für die der Benutzer berechtigt ist (Admin: alle des Mandanten). */
    public List<ProjectResponse> list() {
        AppUser me = userService.current();
        List<Project> result = me.getRole() == Role.ADMIN
                ? projects.findByMandantId(me.getMandant().getId())
                : projects.findByMembersId(me.getId());
        return result.stream().filter(p -> sameMandant(p, me)).map(p -> toResponse(p, me)).toList();
    }

    public ProjectResponse get(Long id) {
        AppUser me = userService.current();
        return toResponse(findVisible(id, me), me);
    }

    public ProjectResponse create(ProjectRequest req) {
        AppUser me = userService.current();
        Project project = new Project(req.name(), req.description(), me.getMandant());
        project.getMembers().add(me);
        return toResponse(projects.save(project), me);
    }

    public ProjectResponse update(Long id, ProjectRequest req) {
        AppUser me = userService.current();
        Project project = findManageable(id, me);
        project.setName(req.name());
        project.setDescription(req.description());
        return toResponse(project, me);
    }

    public ProjectResponse archive(Long id) {
        AppUser me = userService.current();
        Project project = findManageable(id, me);
        project.setArchived(true);
        return toResponse(project, me);
    }

    /** Ersetzt die Mitarbeitenden eines Projekts. */
    public ProjectResponse setMembers(Long id, List<Long> userIds) {
        AppUser me = userService.current();
        Project project = findManageable(id, me);
        List<AppUser> newMembers = users.findAllById(userIds);
        if (newMembers.size() != userIds.stream().distinct().count()
                || newMembers.stream().anyMatch(u -> !u.getMandant().getId().equals(me.getMandant().getId()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ungültige Benutzer");
        }
        project.getMembers().clear();
        project.getMembers().addAll(newMembers);
        if (me.getRole() != Role.ADMIN) {
            project.getMembers().add(me); // Projektleiter sperrt sich nicht selbst aus
        }
        return toResponse(project, me);
    }

    /** Projekt laden, wenn der Benutzer es sehen darf; sonst 404 (Existenz wird nicht verraten). */
    public Project findVisible(Long id, AppUser me) {
        Project project = projects.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        boolean visible = sameMandant(project, me) && (me.getRole() == Role.ADMIN || isMember(project, me));
        if (!visible) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return project;
    }

    private Project findManageable(Long id, AppUser me) {
        Project project = findVisible(id, me);
        if (!canManage(project, me)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return project;
    }

    private boolean canManage(Project project, AppUser me) {
        return me.getRole() == Role.ADMIN || (me.getRole() == Role.PROJEKTLEITER && isMember(project, me));
    }

    private boolean isMember(Project project, AppUser me) {
        return project.getMembers().stream().anyMatch(m -> m.getId().equals(me.getId()));
    }

    private boolean sameMandant(Project project, AppUser me) {
        return project.getMandant().getId().equals(me.getMandant().getId());
    }

    private ProjectResponse toResponse(Project p, AppUser me) {
        int total = tasks.countByProjectId(p.getId());
        int done = tasks.countByProjectIdAndStatus(p.getId(), TaskStatus.DONE);
        int percent = total == 0 ? 0 : done * 100 / total;
        return new ProjectResponse(p.getId(), p.getName(), p.getDescription(), p.isArchived(),
                p.getMembers().stream().map(UserService::toResponse).toList(),
                total, done, percent, canManage(p, me));
    }
}
