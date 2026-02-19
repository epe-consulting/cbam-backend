package com.cbam.backend.installation.repository;

import com.cbam.backend.installation.persistence.entity.Installation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InstallationRepository extends JpaRepository<Installation, Long> {

    List<Installation> findByCompanyId(Long companyId);
}
