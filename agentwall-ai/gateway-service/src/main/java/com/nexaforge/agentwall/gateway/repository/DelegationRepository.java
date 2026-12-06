package com.nexaforge.agentwall.gateway.repository;

import com.nexaforge.agentwall.gateway.domain.Delegation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DelegationRepository extends JpaRepository<Delegation, String> {
}
