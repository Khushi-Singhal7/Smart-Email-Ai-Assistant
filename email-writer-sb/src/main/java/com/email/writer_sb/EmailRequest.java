package com.email.writer_sb;

import lombok.Data;
import org.springframework.stereotype.Component;


@Data
@Component
public class EmailRequest {
    private String emailContent;
    private String tone;

    public String getEmailContent() {
        return emailContent;
    }
    public void setEmailContent(String emailContent) {
        this.emailContent = emailContent;
    }

    public String getTone() {
        return tone;
    }
    public void setTone(String tone) {
        this.tone = tone;
    }
}

