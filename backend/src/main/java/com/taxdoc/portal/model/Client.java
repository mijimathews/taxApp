package com.taxdoc.portal.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.couchbase.core.mapping.Document;
import org.springframework.data.couchbase.core.mapping.Field;
import org.springframework.data.couchbase.core.mapping.id.GeneratedValue;
import org.springframework.data.couchbase.core.mapping.id.GenerationStrategy;

import java.time.Instant;

@Document
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationStrategy.UNIQUE)
    private String id;

    @Field
    @NotBlank(message = "First name is required")
    private String firstName;

    @Field
    @NotBlank(message = "Last name is required")
    private String lastName;

    @Field
    @Email(message = "Invalid email format")
    private String email;

    @Field
    private String phone;

    @Field
    private String ssn;

    @Field
    private int taxYear;

    @Field
    private String status;

    @Field
    private Instant createdAt;

    @Field
    private Instant updatedAt;
}
