package web.dto.request;

import java.util.ArrayList;
import java.util.List;

public class QuestionWithOptionsDto {
    public Long id;
    public String code;
    public String label;
    public String helpText;
    public String questionType;
    public Integer sortOrder;
    public Boolean isRouting;
    /** If true, FE must block Next until this question has an answer (validation). */
    public Boolean required = true;
    public List<OptionDto> options = new ArrayList<>();

    public static class OptionDto {
        public Long id;
        public String code;
        public String label;
        public Integer sortOrder;
    }
}