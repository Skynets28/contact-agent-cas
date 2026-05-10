package com.cas.contact_agent_cas.notification.application.service;

import com.cas.contact_agent_cas.config.LeadConfirmationProperties;
import com.cas.contact_agent_cas.config.LeadNotificationProperties;
import com.cas.contact_agent_cas.lead.infrastructure.persistence.Lead;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class LeadNotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LeadNotificationService.class);

    private final JavaMailSender mailSender;
    private final LeadNotificationProperties leadNotificationProperties;
    private final LeadConfirmationProperties leadConfirmationProperties;

    public LeadNotificationService(
            JavaMailSender mailSender,
            LeadNotificationProperties leadNotificationProperties,
            LeadConfirmationProperties leadConfirmationProperties
    ) {
        this.mailSender = mailSender;
        this.leadNotificationProperties = leadNotificationProperties;
        this.leadConfirmationProperties = leadConfirmationProperties;
    }

    public boolean notifyNewLead(Lead lead) {
        if (!leadNotificationProperties.enabled()) {
            return false;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(leadNotificationProperties.from());
            message.setTo(leadNotificationProperties.to());
            message.setSubject("Nuevo lead CAS - " + lead.getCompany());
            message.setText(buildInternalBody(lead));
            mailSender.send(message);
            return true;
        } catch (MailException exception) {
            LOGGER.warn("Lead notification failed for lead {}", lead.getId(), exception);
            return false;
        }
    }

    public boolean sendLeadConfirmation(Lead lead) {
        if (!leadConfirmationProperties.enabled()) {
            return false;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(leadConfirmationProperties.from());
            message.setTo(lead.getEmail());
            message.setSubject("CAS Infraestructura recibio tu solicitud");
            message.setText(buildLeadConfirmationBody(lead));
            mailSender.send(message);
            return true;
        } catch (MailException exception) {
            LOGGER.warn("Lead confirmation email failed for lead {}", lead.getId(), exception);
            return false;
        }
    }

    private String buildInternalBody(Lead lead) {
        return """
                Nuevo lead desde CAS

                Nombre: %s
                Empresa: %s
                Telefono: %s
                Correo: %s
                Canal preferido: %s
                Horario preferido: %s
                Ubicacion: %s
                Tipo de cliente: %s
                Urgencia: %s
                Servicio detectado: %s
                Categoria: %s
                Mensaje inicial: %s
                Origen: %s
                Fecha: %s
                """.formatted(
                value(lead.getName()),
                value(lead.getCompany()),
                value(lead.getPhone()),
                value(lead.getEmail()),
                value(lead.getPreferredContactChannel()),
                value(lead.getPreferredContactTime()),
                value(lead.getProjectLocation()),
                value(lead.getCustomerType()),
                value(lead.getUrgency()),
                value(lead.getDetectedService()),
                value(lead.getPrimaryCategory()),
                value(lead.getInitialMessage()),
                value(lead.getSource()),
                value(lead.getCreatedAt())
        );
    }

    private String buildLeadConfirmationBody(Lead lead) {
        return """
                Hola %s,

                Recibimos tu solicitud para CAS Infraestructura.

                Un especialista podra revisar la informacion que nos compartiste y contactarte para continuar con el diagnostico de tu proyecto.

                Resumen recibido:
                Empresa: %s
                Telefono: %s
                Correo: %s
                Servicio de interes: %s
                Mensaje: %s

                Gracias por contactar a CAS Infraestructura.
                """.formatted(
                value(lead.getName()),
                value(lead.getCompany()),
                value(lead.getPhone()),
                value(lead.getEmail()),
                value(lead.getDetectedService()),
                value(lead.getInitialMessage())
        );
    }

    private String value(Object value) {
        return value == null ? "-" : value.toString();
    }
}
