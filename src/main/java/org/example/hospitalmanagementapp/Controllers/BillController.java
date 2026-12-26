package org.example.hospitalmanagementapp.Controllers;

import jakarta.persistence.EntityNotFoundException;
import org.example.hospitalmanagementapp.Dtos.BillRequestDto;
import org.example.hospitalmanagementapp.Models.Bill;
import org.example.hospitalmanagementapp.Services.BillService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/bills")
public class BillController {

    private final BillService billService;

    public BillController(BillService billService){
        this.billService = billService;
    }

    @GetMapping
    public Page<Bill> findAllBill(@RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size){
        return billService.findAllBills(page, size);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Bill> findBillById(@PathVariable Long id){
        Optional<Bill> bill = billService.getBillById(id);
        return bill.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<Bill>> findBillsByPatientId(@PathVariable Long patientId) {
        Optional<List<Bill>> bills = billService.findBillsByPatientId(patientId);
        return bills.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> createBill(@RequestBody BillRequestDto billRequestDto){
        try {
            return ResponseEntity.ok(billService.createBill(billRequestDto));
        } catch (EntityNotFoundException e) {
            // The patient or the doctor does not exist, so no bill was saved
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBillById(@PathVariable Long id){
        billService.deleteBillById(id);
        return ResponseEntity.noContent().build();
    }
}
