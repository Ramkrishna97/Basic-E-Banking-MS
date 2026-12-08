package com.example.basic_e_banking_ms.service;

import com.example.basic_e_banking_ms.entity.Account;
import com.example.basic_e_banking_ms.entity.enums.AccountStatus;
import com.example.basic_e_banking_ms.entity.enums.AccountType;
import com.example.basic_e_banking_ms.repository.AccountRepository;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.XSlf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Optional;
@Slf4j
public class WithdrawService {
    @Autowired
    private AccountRepository repo;
    private AccountService service;

    public void withdraw(long id , double amount){
        // get id , check it's validation of account id, status , balance  .Then only proceed for withdraw
        try{
            Account requestedAcc = repo.findById(id).get();
            boolean eligible=checkEligibility(requestedAcc , amount);
            if(eligible) {
                withdrawAmount(requestedAcc, amount);
            }
        }
        catch(Exception e){
            log.error("Exception occured while fetching account details for id- {} , exception - {}",id,e );
        }
    }

    public boolean checkEligibility(Account requestedAcc , double amount){
        if(amount>0){
            StringBuilder reason = new StringBuilder("Reason for failing the eligibility - ");
//            Account requestedAcc = account.get();
            String accNumber=requestedAcc.getAccountNumber();
            AccountType accType=requestedAcc.getAccountType();
            AccountStatus status= requestedAcc.getStatus();
            double avblBalance = requestedAcc.getBalance();

            boolean a= accType!=AccountType.DEMAT?true:false;
            boolean b=status==AccountStatus.ACTIVE?true:false;
            boolean blc = avblBalance> amount ?true:false;
            log.info("Found eligibility data as - Acc type : {} , Acc status : {} , avbl balance : {} , requested amount : {}",
                    accType , status , avblBalance , amount);
            log.warn (" all condition must be true , otherwise not eligible - {} + {} + {}", a , b , blc);
            return a&&b&&blc;
        }
        return false;
    }
    public void withdrawAmount(Account givenAcc ,double amount){
        try {
            Double avblBalance = givenAcc.getBalance();
            log.info("Current balance - {}", avblBalance);

            avblBalance -= amount;
            givenAcc.setBalance(avblBalance);
            log.info("Balance updated - {} .", avblBalance);
        }catch(Exception e ){
            log.error("Withdraw amount failed for amount- {} , account number - {}", amount, givenAcc.getAccountNumber());
        }

    }
}
