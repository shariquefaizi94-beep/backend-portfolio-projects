package com.nexaforge.agentwall.policy.repository;

import com.nexaforge.agentwall.policy.domain.PolicyBundle;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PolicyBundleRepository extends JpaRepository<PolicyBundle, String> {
}
