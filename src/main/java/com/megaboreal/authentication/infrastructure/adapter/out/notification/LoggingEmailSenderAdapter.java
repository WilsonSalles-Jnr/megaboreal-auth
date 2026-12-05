package com.megaboreal.authentication.infrastructure.adapter.out.notification;

import com.megaboreal.authentication.domain.port.out.EmailSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingEmailSenderAdapter implements EmailSender {

	private static final Logger log = LoggerFactory.getLogger(LoggingEmailSenderAdapter.class);

	@Override
	public void enviar(String destinatario, String assunto, String corpo) {
		log.info("[EMAIL] Para: {} | Assunto: {} | Corpo: {}", destinatario, assunto, corpo);
	}
}
