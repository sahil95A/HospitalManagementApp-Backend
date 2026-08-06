package org.example.hospitalmanagementapp.Repositories;

import org.example.hospitalmanagementapp.Models.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {
}
