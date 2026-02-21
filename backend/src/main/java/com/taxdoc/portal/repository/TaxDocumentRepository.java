package com.taxdoc.portal.repository;

import com.taxdoc.portal.model.TaxDocument;
import org.springframework.data.couchbase.repository.Collection;
import org.springframework.data.couchbase.repository.CouchbaseRepository;
import org.springframework.data.couchbase.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
@Collection("tax_documents")
public interface TaxDocumentRepository extends CouchbaseRepository<TaxDocument, String> {

    List<TaxDocument> findByClientId(String clientId);

    @Query("#{#n1ql.selectEntity} WHERE #{#n1ql.filter} AND extractionStatus = $1")
    List<TaxDocument> findByExtractionStatus(String status);

    @Query("SELECT documentType, COUNT(*) as count FROM `taxdoc-portal`.`_default`.`tax_documents` GROUP BY documentType")
    List<Map<String, Object>> countByDocumentType();

    @Query("SELECT extractionStatus, COUNT(*) as count FROM `taxdoc-portal`.`_default`.`tax_documents` GROUP BY extractionStatus")
    List<Map<String, Object>> countByExtractionStatus();

    void deleteByClientId(String clientId);
}
