package dentalclinic.model.transactions;

import java.time.LocalDate;

public abstract class Transaction {
    private final int transactionID;
    private LocalDate transactionDate;

    protected Transaction(int transactionID, LocalDate transactionDate) {

        validateTransaction(transactionID, transactionDate);

        this.transactionID = transactionID;
        this.transactionDate = transactionDate;
    }

    public abstract double getAmount();
    public abstract String getDescription();

    public int getTransactionID() {
        return transactionID;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {

        validateTransaction(this.transactionID, transactionDate);

        this.transactionDate = transactionDate;
    }

    private void validateTransaction(int transactionID, LocalDate transactionDate) {

        // 0 means "not saved yet": the database assigns the real ID on insert
        if (transactionID < 0) {
            throw new IllegalArgumentException("Transaction ID must be positive.");
        }

        if (transactionDate == null) {
            throw new IllegalArgumentException("Transaction date cannot be null.");
        }
    }
}