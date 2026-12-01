package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Project;
import java.util.List;

public interface ProjectService {

    Project createProject(Project project);

    List<Project> getAllProjects();

    List<Project> getProjectBySkill(String skill);

    Project getProjectById(Long id);

    List<Project> getAllProjectsForDeveloper(Long developerId);

    Project updateProject(Long id, Project project);
}