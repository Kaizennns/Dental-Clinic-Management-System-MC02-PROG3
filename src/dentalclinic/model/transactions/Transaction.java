package dentalclinic.model.transactions;

import java.time.LocalDate;

public abstract class Transaction {
private final int transactionID;
private LocalDate transactionDate;


protected Transaction(int transactionID, LocalDate transactionDate) {

    if (transactionID <= 0) {
        throw new IllegalArgumentException("Transaction ID must be positive.");
    }

    if (transactionDate == null) {
        throw new IllegalArgumentException("Transaction date cannot be null.");
    }

    this.transactionID = transactionID;
    setTransactionDate(transactionDate);
}
public abstract double getAmount();

public int getTransactionID() {
    return transactionID;
}

public LocalDate getTransactionDate() {
    return transactionDate;
}

public void setTransactionDate(LocalDate transactionDate) {
    if (transactionDate == null) {
        throw new IllegalArgumentException("Transaction date cannot be null.");
    }

    this.transactionDate = transactionDate;
}
}
