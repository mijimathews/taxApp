package com.taxdoc.portal.config;

import com.couchbase.client.java.Cluster;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CouchbaseIndexConfig {

    private static final Logger log = LoggerFactory.getLogger(CouchbaseIndexConfig.class);

    @Autowired
    private Cluster couchbaseCluster;

    @PostConstruct
    public void createIndexes() {
        String[] indexes = {
            "CREATE PRIMARY INDEX IF NOT EXISTS ON `taxdoc-portal`.`_default`.`clients`",
            "CREATE PRIMARY INDEX IF NOT EXISTS ON `taxdoc-portal`.`_default`.`tax_documents`",
            "CREATE INDEX IF NOT EXISTS idx_client_status ON `taxdoc-portal`.`_default`.`clients`(status)",
            "CREATE INDEX IF NOT EXISTS idx_client_taxYear ON `taxdoc-portal`.`_default`.`clients`(taxYear)",
            "CREATE INDEX IF NOT EXISTS idx_doc_clientId ON `taxdoc-portal`.`_default`.`tax_documents`(clientId)",
            "CREATE INDEX IF NOT EXISTS idx_doc_extractionStatus ON `taxdoc-portal`.`_default`.`tax_documents`(extractionStatus)",
            "CREATE INDEX IF NOT EXISTS idx_doc_documentType ON `taxdoc-portal`.`_default`.`tax_documents`(documentType)"
        };

        for (String index : indexes) {
            try {
                couchbaseCluster.query(index);
                log.info("Index created or already exists: {}", index);
            } catch (Exception e) {
                log.warn("Failed to create index: {} — {}", index, e.getMessage());
            }
        }
    }
}
