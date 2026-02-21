package com.taxdoc.portal.repository;

import com.taxdoc.portal.model.Client;
import org.springframework.data.couchbase.repository.Collection;
import org.springframework.data.couchbase.repository.CouchbaseRepository;
import org.springframework.data.couchbase.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Collection("clients")
public interface ClientRepository extends CouchbaseRepository<Client, String> {

    List<Client> findByStatus(String status);

    List<Client> findByTaxYear(int taxYear);

    List<Client> findByStatusAndTaxYear(String status, int taxYear);

    @Query("#{#n1ql.selectEntity} WHERE #{#n1ql.filter} AND (LOWER(firstName) LIKE LOWER($1) OR LOWER(lastName) LIKE LOWER($1) OR LOWER(email) LIKE LOWER($1))")
    List<Client> searchByNameOrEmail(String searchTerm);
}
