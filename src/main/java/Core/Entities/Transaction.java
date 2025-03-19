package Core.Entities;

import Core.ValueObjects.Money;
import Core.ValueObjects.TransactionType;

import java.util.Date;
import java.util.UUID;

public class Transaction {
    public  UUID id;
    public  String accountId;
    public  Date date;
    public  TransactionType type;
    public  Money usedMoney;

    public Transaction(TransactionType type, Money usedMoney, Date dateTime, String accountId) {
        this.id = UUID.randomUUID();
        this.type = type;
        this.usedMoney = usedMoney;
        this.date = dateTime;
        this.accountId = accountId;
    }

    public Transaction(UUID id, TransactionType type, Money usedMoney, Date dateTime, String accountId) {
        this.id = id;
        this.type = type;
        this.usedMoney = usedMoney;
        this.date = dateTime;
        this.accountId = accountId;
    }
}
