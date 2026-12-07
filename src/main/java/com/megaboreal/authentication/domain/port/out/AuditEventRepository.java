package com.megaboreal.authentication.domain.port.out;

import com.megaboreal.authentication.domain.model.AuditEvent;

public interface AuditEventRepository {

	AuditEvent save(AuditEvent auditEvent);
}
