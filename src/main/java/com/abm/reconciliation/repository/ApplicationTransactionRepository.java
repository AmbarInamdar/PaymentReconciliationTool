package com.abm.reconciliation.repository;

import com.abm.reconciliation.entity.ApplicationTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ApplicationTransactionRepository extends JpaRepository<ApplicationTransaction, Long> {

}