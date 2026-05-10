package com.cas.contact_agent_cas.lead.infrastructure.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeadDiagnosisRepository extends JpaRepository<LeadDiagnosis, UUID> {
}
