package com.taxdoc.portal.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.couchbase.core.mapping.Document;
import org.springframework.data.couchbase.core.mapping.Field;
import org.springframework.data.couchbase.core.mapping.id.GeneratedValue;
import org.springframework.data.couchbase.core.mapping.id.GenerationStrategy;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Document
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaxDocument {

    @Id
    @GeneratedValue(strategy = GenerationStrategy.UNIQUE)
    private String id;

    @Field
    private String clientId;

    @Field
    private String documentType;

    @Field
    private String fileName;

    @Field
    private Instant uploadedAt;

    @Field
    private String extractionStatus;

    @Field
    private Map<String, String> extractedFields = new HashMap<>();

    @Field
    private String reviewNotes;

    @Field
    private String reviewedBy;

    @Field
    private Instant reviewedAt;
}
