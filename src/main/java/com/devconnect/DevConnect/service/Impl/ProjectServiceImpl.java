package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.ProjectService;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final Map<Long, Project> projectStore =
            new ConcurrentHashMap<>();

    private final AtomicLong counter = new AtomicLong(1);

    @Override
    public Project createProject(Project project) {
        project.setProjectId(counter.getAndIncrement());
        projectStore.put(project.getProjectId(), project);
        return project;
    }

    @Override
    public List<Project> getAllProjects() {
        return new ArrayList<>(projectStore.values());
    }

    @Override
    public Project getProjectById(Long id) {
        Project project = projectStore.get(id);

        if (project == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Project not found");
        }

        return project;
    }

    @Override
    public List<Project> getProjectBySkill(String skill) {

        List<Project> result = new ArrayList<>();

        for (Project project : projectStore.values()) {
            if (project.getSkills() != null &&
                project.getSkills().contains(skill)) {
                result.add(project);
            }
        }

        return result;
    }

    @Override
    public List<Project> getAllProjectsForDeveloper(Long developerId) {

        List<Project> result = new ArrayList<>();

        for (Project project : projectStore.values()) {
            if (developerId.equals(project.getOwnerId()) ||
                (project.getMembers() != null &&
                 project.getMembers().contains(developerId))) {
                result.add(project);
            }
        }

        return result;
    }

    @Override
    public Project updateProject(Long id, Project project) {

        Project existing = getProjectById(id);

        project.setProjectId(id);
        project.setCreatedAt(existing.getCreatedAt());

        projectStore.put(id, project);

        return project;
    }
}