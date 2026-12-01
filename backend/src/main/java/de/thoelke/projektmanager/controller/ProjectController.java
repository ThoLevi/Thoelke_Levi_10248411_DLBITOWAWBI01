package de.thoelke.projektmanager.controller;

import de.thoelke.projektmanager.dto.Dtos.MembersRequest;
import de.thoelke.projektmanager.dto.Dtos.ProjectRequest;
import de.thoelke.projektmanager.dto.Dtos.ProjectResponse;
import de.thoelke.projektmanager.service.ProjectService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public List<ProjectResponse> list() {
        return projectService.list();
    }

    @GetMapping("/{id}")
    public ProjectResponse get(@PathVariable Long id) {
        return projectService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','PROJEKTLEITER')")
    public ProjectResponse create(@Valid @RequestBody ProjectRequest request) {
        return projectService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PROJEKTLEITER')")
    public ProjectResponse update(@PathVariable Long id, @Valid @RequestBody ProjectRequest request) {
        return projectService.update(id, request);
    }

    @PostMapping("/{id}/archive")
    @PreAuthorize("hasAnyRole('ADMIN','PROJEKTLEITER')")
    public ProjectResponse archive(@PathVariable Long id) {
        return projectService.archive(id);
    }

    @PutMapping("/{id}/members")
    @PreAuthorize("hasAnyRole('ADMIN','PROJEKTLEITER')")
    public ProjectResponse setMembers(@PathVariable Long id, @Valid @RequestBody MembersRequest request) {
        return projectService.setMembers(id, request.userIds());
    }
}
