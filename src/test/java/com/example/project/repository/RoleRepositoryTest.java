package com.example.project.repository;

import static org.assertj.core.api.Assertions.assertThat;
import com.example.project.model.Role;
import com.example.project.model.RoleName;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RoleRepositoryTest {

    @Autowired
    private RoleRepository roleRepository;

    @Test
    @DisplayName("Find role by name - Returns role")
    void findByName_ValidRoleName_ReturnsRole() {
        RoleName roleName = RoleName.ROLE_USER;

        Optional<Role> roleOpt = roleRepository.findByName(roleName);

        assertThat(roleOpt).isPresent();
        assertThat(roleOpt.get().getName()).isEqualTo(roleName);
    }
}
