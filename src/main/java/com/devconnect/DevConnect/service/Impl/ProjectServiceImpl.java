package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.*;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                               DeveloperRepository developerRepository,
                               SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public ProjectResponseDTO getProjectById(Long id) {
        return toResponse(findProject(id));
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.getProjectBySkill(skill).stream().map(this::toResponse).toList();
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        if (!developerRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return projectRepository.findByDeveloperId(id).stream().map(this::toResponse).toList();
    }

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void setMembers(Project project, List<Long> ids) {
        if (ids == null) {
            project.getMembers().clear();
            return;
        }
        if (ids.contains(null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        if (ids.stream().distinct().count() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        project.getMembers().removeIf(member -> !ids.contains(member.getDeveloper().getDeveloperId()));
        for (Long id : ids) {
            boolean enrolled = project.getMembers().stream()
                    .anyMatch(member -> member.getDeveloper().getDeveloperId().equals(id));
            if (!enrolled) {
                Developer developer = findDeveloper(id);
                project.getMembers().add(new ProjectMember(developer, project, ProjectMemberRole.CONTRIBUTOR));
            }
        }
    }

    private List<Skill> findSkills(List<Long> ids) {
        if (ids == null) {
            return List.of();
        }
        List<Skill> skills = skillRepository.findAllById(ids);
        if (skills.size() != ids.stream().distinct().count()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return skills;
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        if (request.getProjectTitle() == null || request.getDescription() == null || request.getOwnerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setOwner(findDeveloper(request.getOwnerId()));
        project.setGithubUrl(request.getGithubUrl());
        project.setTechStack(findSkills(request.getSkillIds()));
        setMembers(project, request.getMemberIds());
        return toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    public ProjectResponseDTO replaceProject(Long id, ReplaceProjectRequestDTO request) {
        Project project = findProject(id);
        if (request.getProjectTitle() == null || request.getDescription() == null || request.getOwnerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setOwner(findDeveloper(request.getOwnerId()));
        project.setGithubUrl(request.getGithubUrl());
        project.setTechStack(findSkills(request.getSkillIds()));
        setMembers(project, request.getMemberIds());
        return toResponse(projectRepository.saveAndFlush(project));
    }

    @Override
    public ProjectResponseDTO updateProject(Long id, UpdateProjectRequestDTO request) {
        Project project = findProject(id);
        if (request.getProjectTitle() != null) {
            project.setProjectTitle(request.getProjectTitle());
        }
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }
        if (request.getOwnerId() != null) {
            project.setOwner(findDeveloper(request.getOwnerId()));
        }
        if (request.getGithubUrl() != null) {
            project.setGithubUrl(request.getGithubUrl());
        }
        if (request.getSkillIds() != null) {
            project.setTechStack(findSkills(request.getSkillIds()));
        }
        if (request.getMemberIds() != null) {
            setMembers(project, request.getMemberIds());
        }
        return toResponse(projectRepository.saveAndFlush(project));
    }

    private ProjectResponseDTO toResponse(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setDescription(project.getDescription());
        response.setGithubUrl(project.getGithubUrl());
        response.setOwnerId(project.getOwner().getDeveloperId());
        response.setCreatedAt(project.getCreatedAt());
        response.setSkillIds(project.getTechStack().stream().map(Skill::getId).sorted().toList());
        response.setMemberIds(project.getMembers().stream()
                .map(member -> member.getDeveloper().getDeveloperId()).sorted().toList());
        return response;
    }
}
