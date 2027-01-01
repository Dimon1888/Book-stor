package com.example.project.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.project.AbstractIntegrationTest;
import com.example.project.model.Role;
import com.example.project.model.RoleName;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.transaction.annotation.Transactional;

@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Transactional
class RoleRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private RoleRepository roleRepository;

    @Test
    @DisplayName("Find role by name - Existing role name - Returns role")
    void findByName_ValidRoleName_ReturnsRole() {
        RoleName roleName = RoleName.ROLE_USER;

        Optional<Role> roleOpt = roleRepository.findByName(roleName);

        assertThat(roleOpt).isPresent();
        assertThat(roleOpt.get().getName()).isEqualTo(roleName);
    }

    @Test
    @DisplayName("Find role by name - Admin role name - Returns role")
    void findByName_AdminRoleName_ReturnsRole() {
        RoleName roleName = RoleName.ROLE_ADMIN;

        Optional<Role> roleOpt = roleRepository.findByName(roleName);

        assertThat(roleOpt).isPresent();
        assertThat(roleOpt.get().getName()).isEqualTo(roleName);
    }

    @Test
    @DisplayName("Find role by name - Null role name - Returns empty Optional")
    void findByName_NullRoleName_ReturnsEmpty() {
        Optional<Role> roleOpt = roleRepository.findByName(null);

        assertThat(roleOpt).isEmpty();
    }
}
