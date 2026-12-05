package com.megaboreal.authentication.domain.port.out;

public interface EmailSender {

	void enviar(String destinatario, String assunto, String corpo);
}
