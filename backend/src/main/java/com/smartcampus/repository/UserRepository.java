package com.smartcampus.repository;

import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.*;
import java.util.*;

public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    long countByRole(Role role);
    List<User> findByRole(Role role);
    List<User> findByDepartmentIdAndRoleIn(String departmentId, Collection<Role> roles);
}
