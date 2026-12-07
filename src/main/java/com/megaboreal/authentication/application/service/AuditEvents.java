package com.megaboreal.authentication.application.service;

import com.megaboreal.authentication.domain.model.AuditEvent;
import com.megaboreal.authentication.domain.port.out.AuditEventRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AuditEvents {

	private final AuditEventRepository auditEventRepository;

	public AuditEvents(AuditEventRepository auditEventRepository) {
		this.auditEventRepository = auditEventRepository;
	}

	public void record(String eventType, UUID actorUserId, UUID organizationId, String result,
			String details) {
		AuditEvent event = new AuditEvent();
		event.setEventType(eventType);
		event.setActorUserId(actorUserId);
		event.setOrganizationId(organizationId);
		event.setResult(result);
		event.setDetails(details);
		auditEventRepository.save(event);
	}
}
