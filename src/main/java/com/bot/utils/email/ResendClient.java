package com.bot.utils.email;

import com.resend.Resend;
import com.resend.services.emails.model.CreateEmailOptions;
import com.resend.services.emails.model.CreateEmailResponse;
import org.springframework.stereotype.Service;

@Service
public class ResendClient {
    public void sendEmail(String resendKey, String resendFrom, String to, String subject, String html) {
        Resend resend = new Resend(resendKey);

        CreateEmailOptions params = CreateEmailOptions.builder()
                .from(resendFrom)
                .to(to)
                .subject(subject)
                .html(html)
                .build();

        try {
            CreateEmailResponse data = resend.emails().send(params);

            System.out.println("Email enviado com sucesso.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
