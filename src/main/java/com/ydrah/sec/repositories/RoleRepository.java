package com.ydrah.sec.repositories;

import com.ydrah.sec.Enum.RoleEnum;
import com.ydrah.sec.Model.Role;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends CrudRepository<Role, Integer> {
    Role findByRole(RoleEnum role);
}
