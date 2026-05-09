package com.cas.contact_agent_cas.lead;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeadDiagnosisRepository extends JpaRepository<LeadDiagnosis, UUID> {
}
