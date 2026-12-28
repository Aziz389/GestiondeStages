package tn.iit.stages.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.entity.Admin;

public interface AdminRepository extends JpaRepository<Admin, Long> {
}
