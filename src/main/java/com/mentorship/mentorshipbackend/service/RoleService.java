package com.mentorship.mentorshipbackend.service;

import com.mentorship.mentorshipbackend.entity.Role;
import org.springframework.stereotype.Service;
import com.mentorship.mentorshipbackend.repository.RoleRepository;

import java.util.List;
import java.util.Optional;

public interface RoleService {
    List<Role> getAllRoles();
    Optional<Role> getRoleById(Long id);
    Optional<Role> getRoleByName(String name);
    Role createRole(Role role);
    Role updateRole(Long id, Role role);
    void deleteRole(Long id);
}