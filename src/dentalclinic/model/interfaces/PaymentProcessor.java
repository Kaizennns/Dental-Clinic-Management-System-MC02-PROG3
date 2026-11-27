package dentalclinic.model.interfaces;

import dentalclinic.model.transactions.Payment;

public interface PaymentProcessor {
      boolean processPayment(Payment payment);

}
