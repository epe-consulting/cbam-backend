package web.dto.response;

/**
 * Localized question option as returned by /question-options/*. Same JSON fields as the former
 * {@code QuestionOption} entity response; {@code label} is in the request language (fallback: Bosnian).
 */
public class QuestionOptionDto {
    public Long id;
    public String code;
    public String label;
    public Integer sortOrder;
}
