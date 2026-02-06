package com.cbam.backend.question.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "default_next_step")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DefaultNextStep {

    @Id
    @Column(name = "from_step_code", length = 128)
    private String fromStepCode;

    @Column(name = "to_step_code", nullable = false, length = 128)
    private String toStepCode;
}
