package com.nexaforge.agentwall.ledger.repository;

import com.nexaforge.agentwall.ledger.domain.LedgerEventEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface LedgerEventRepository extends JpaRepository<LedgerEventEntity, Long> {

    LedgerEventEntity findTopByOrderBySeqDesc();

    @Query("""
            select e from LedgerEventEntity e
            where (:subject is null or e.subjectSpiffeId = :subject)
              and (:tool is null or e.targetTool = :tool)
              and (:from is null or e.eventTimestamp >= :from)
              and (:to is null or e.eventTimestamp <= :to)
            order by e.seq desc
            """)
    Page<LedgerEventEntity> search(@Param("subject") String subject,
                                    @Param("tool") String tool,
                                    @Param("from") Instant from,
                                    @Param("to") Instant to,
                                    Pageable pageable);
}
