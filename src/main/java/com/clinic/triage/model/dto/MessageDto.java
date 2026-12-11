package com.clinic.triage.model.dto;

import com.clinic.triage.model.entity.ChatMessage;
import com.clinic.triage.model.enums.SenderType;

import java.time.LocalDateTime;

public class MessageDto {

    private Long id;
    private SenderType sender;
    private String content;
    private boolean isQuestion;
    private int questionNumber;
    private LocalDateTime timestamp;

    public MessageDto() {
    }

    public static MessageDto fromEntity(ChatMessage message) {
        if (message == null) {
            return null;
        }
        MessageDto dto = new MessageDto();
        dto.setId(message.getId());
        dto.setSender(message.getSender());
        dto.setContent(message.getContent());
        dto.setQuestion(message.isQuestion());
        dto.setQuestionNumber(message.getQuestionNumber());
        dto.setTimestamp(message.getTimestamp());
        return dto;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SenderType getSender() {
        return sender;
    }

    public void setSender(SenderType sender) {
        this.sender = sender;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isQuestion() {
        return isQuestion;
    }

    public void setQuestion(boolean question) {
        isQuestion = question;
    }

    public int getQuestionNumber() {
        return questionNumber;
    }

    public void setQuestionNumber(int questionNumber) {
        this.questionNumber = questionNumber;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
