package com.portfolio.agentwall.gateway.repository;

import com.portfolio.agentwall.gateway.domain.Delegation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DelegationRepository extends JpaRepository<Delegation, String> {
}
