package com.megaboreal.authentication.infrastructure.adapter.out.notification;

import com.megaboreal.authentication.domain.port.out.EmailSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.mail", name = "provider", havingValue = "smtp")
public class SmtpEmailSenderAdapter implements EmailSender {

	private static final Logger log = LoggerFactory.getLogger(SmtpEmailSenderAdapter.class);

	private final JavaMailSender mailSender;
	private final String from;

	public SmtpEmailSenderAdapter(JavaMailSender mailSender, @Value("${app.mail.from}") String from) {
		this.mailSender = mailSender;
		this.from = from;
	}

	@Override
	public void enviar(String destinatario, String assunto, String corpo) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(from);
		message.setTo(destinatario);
		message.setSubject(assunto);
		message.setText(corpo);
		mailSender.send(message);
		log.info("[EMAIL-SMTP] enviado para {}: {}", destinatario, assunto);
	}
}
