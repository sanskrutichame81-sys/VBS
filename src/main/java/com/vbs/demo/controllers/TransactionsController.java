package com.vbs.demo.controllers;

import com.vbs.demo.dto.TransactionDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
    @CrossOrigin(origins = "*")
    public class TransactionsController
    {
        @Autowired
        UserRepo userRepo;
        @Autowired
        TransactionRepo transactionRepo;
        @PostMapping("/deposit")
        public String deposit(@RequestBody TransactionDto obj)
        {
            User user = userRepo.findById(obj.getId())
                    .orElseThrow(()->new RuntimeException("User not found"));
            double newBalance = user.getBalance() + obj.getAmount();
            user.setBalance(newBalance);
            userRepo.save(user);


            Transactions t=new Transactions();
            t.setAmount(obj.getAmount());
            t.setCurrBalance(newBalance);
            t.setDescription("Rs "+obj.getAmount()+" Deposited Successfully");
            t.setUserId(obj.getId());
            transactionRepo.save(t);
            return"Deposit Successful";

        }
        @PostMapping("/withdraw")
        public String withdraw(@RequestBody TransactionDto obj)
        {
            User user = userRepo.findById(obj.getId())
                    .orElseThrow(()->new RuntimeException("User not found"));
            double newBalance = user.getBalance() - obj.getAmount();
            if (newBalance < 0)
            {
                return " insufficient balance";
            }
            user.setBalance(newBalance);
            userRepo.save(user);


            Transactions t=new Transactions();
            t.setAmount(obj.getAmount());
            t.setCurrBalance(newBalance);
            t.setDescription("Rs "+obj.getAmount()+" withdrawal Successfully");
            t.setUserId(obj.getId());
            transactionRepo.save(t);
            return"withdrawal Successful";

        }

        @PostMapping("/transfer")
        public String transfer(@RequestBody TransferDto obj)
        {
            User sender = userRepo.findById(obj.getId())
                    .orElseThrow(()->new RuntimeException ("User not found"));
            User rec = userRepo.findByUsername(obj.getUsername());
            if(rec==null) return "User not found";
            if(obj.getAmount()<1) return "Invalid Amount";
            if(sender.getId()==rec.getId()) return "self transfer not allowed";
            double sBalance = sender.getBalance()-obj.getAmount();
            if(sBalance<0) return "Insufficient Balance";
            sender.setBalance(sBalance);
            rec.setBalance(rec.getBalance()+obj.getAmount());
            userRepo.save(sender);
            userRepo.save(rec);

            Transactions t1 = new Transactions();
            Transactions t2 = new Transactions();

            t1.setAmount(obj.getAmount());
            t1.setCurrBalance(sBalance);
            t1.setDescription("Rs "+obj.getAmount()+"Sent to "+obj.getUsername());
            t1.setUserId(sender.getId());

            t2.setAmount(obj.getAmount());
            t2.setCurrBalance(rec.getBalance());
            t2.setDescription("Rs "+obj.getAmount()+"Receive from "+sender.getUsername());
            t2.setUserId(rec.getId());
            transactionRepo.save(t1);
            transactionRepo.save(t2);
            return "Transfer completed Successfully";
        }
        @GetMapping("/passbook/{id}")
        public List<Transactions> getPassbook(@PathVariable int id)
        {
            return transactionRepo.findAllByUserId(id);
        }
    }








