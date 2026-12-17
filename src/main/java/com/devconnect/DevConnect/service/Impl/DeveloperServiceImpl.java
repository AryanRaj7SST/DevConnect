package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.*;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                 SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public DeveloperResponseDTO getDeveloperById(Long id) {
        return toResponse(findDeveloper(id));
    }

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream().map(this::toResponse).toList();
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
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        if (request.getName() == null || request.getEmail() == null ||
                request.getPhoneNumber() == null || request.getBio() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        if (developerRepository.existsByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.getSkills().clear();
        developer.addSkills(findSkills(request.getSkillIds()));
        return toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(Long id, ReplaceDeveloperRequestDTO request) {
        Developer developer = findDeveloper(id);
        if (request.getName() == null || request.getEmail() == null ||
                request.getPhoneNumber() == null || request.getBio() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        if (developerRepository.existsByEmailAndDeveloperIdNot(request.getEmail(), id) ||
                developerRepository.existsByPhoneNumberAndDeveloperIdNot(request.getPhoneNumber(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.getSkills().clear();
        developer.addSkills(findSkills(request.getSkillIds()));
        return toResponse(developerRepository.saveAndFlush(developer));
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(Long id, UpdateDeveloperRequestDTO request) {
        Developer developer = findDeveloper(id);
        if (developerRepository.existsByEmailAndDeveloperIdNot(request.getEmail(), id) ||
                developerRepository.existsByPhoneNumberAndDeveloperIdNot(request.getPhoneNumber(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        if (request.getName() != null) {
            developer.setName(request.getName());
        }
        if (request.getEmail() != null) {
            developer.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null) {
            developer.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }
        if (request.getGithubUrl() != null) {
            developer.setGitHubURL(request.getGithubUrl());
        }
        if (request.getLinkedInUrl() != null) {
            developer.setLinkedInURL(request.getLinkedInUrl());
        }
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getSkillIds() != null) {
            developer.getSkills().clear();
            developer.addSkills(findSkills(request.getSkillIds()));
        }
        return toResponse(developerRepository.saveAndFlush(developer));
    }

    private DeveloperResponseDTO toResponse(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setId(developer.getDeveloperId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setBio(developer.getBio());
        response.setGithubUrl(developer.getGitHubURL());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setActiveProjectCount(developer.getActiveProjectCount());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        response.setSkillIds(developer.getSkills().stream().map(Skill::getId).sorted().toList());
        return response;
    }
}
