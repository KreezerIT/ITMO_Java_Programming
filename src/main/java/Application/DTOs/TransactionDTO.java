package Application.DTOs;

import Core.ValueObjects.Money;
import Core.ValueObjects.TransactionType;

import java.util.Date;
import java.util.UUID;


public class TransactionDTO {
    public final UUID id;
    public final UUID accountid;
    public  final Date date;
    public  final TransactionType type;
    public  final Money usedMoney;


    public TransactionDTO(UUID id, UUID Accountid, Date date, TransactionType type, Money usedMoney) {
        this.id = id;
        this.accountid = Accountid;
        this.date = date;
        this.type = type;
        this.usedMoney = usedMoney;
    }
}
