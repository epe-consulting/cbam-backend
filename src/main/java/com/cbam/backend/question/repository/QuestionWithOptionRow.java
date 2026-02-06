package com.cbam.backend.question.repository;

public interface QuestionWithOptionRow {
    Long getId();
    String getCode();
    String getLabel();
    String getHelpText();
    String getQuestionType();
    Integer getSortOrder();
    Boolean getIsRouting();
    Boolean getRequired();

    Long getOptionId();
    String getOptionCode();
    String getOptionLabel();
    Integer getOptionSortOrder();
}