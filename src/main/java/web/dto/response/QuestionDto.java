package web.dto.response;

import java.time.OffsetDateTime;

/**
 * Localized question as returned by /questions/all, /questions/{id}, /questions/by-code and
 * /questions/by-step. Same JSON fields as the former {@code Question} entity response;
 * {@code label} / {@code helpText} are in the request language (fallback: Bosnian base text).
 */
public class QuestionDto {
    public Long id;
    public String code;
    public String questionType;
    public String label;
    public String helpText;
    public String stepCode;
    public Integer sortOrder;
    public Boolean isRouting;
    public Boolean required;
    public OffsetDateTime createdAt;
}
