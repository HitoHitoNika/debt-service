package de.hitohitonika.debt;

import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.persistence.PersistenceException;
import org.hibernate.exception.ConstraintViolationException;

import java.math.BigDecimal;
import java.util.List;

@ApplicationScoped
public class PaymentInfoService {
    private final BigDecimal costPerUser = new BigDecimal("5.60");

    @Scheduled(cron = "0 0 1 1 * ?")
    @Transactional
    public void incrementDebt(){
        PaymentInfo.update("debt = debt + ?1", costPerUser);
    }

    /**
     * Atomic in-database update: concurrent payments can no longer overwrite each other
     * (previously read-modify-write via dirty checking).
     */
    @Transactional
    public PaymentInfo payDebt(String name, BigDecimal amount) {
        int updated = PaymentInfo.update("debt = debt - ?1 where name = ?2", amount, name);

        if (updated == 0) {
            return null;
        }

        return PaymentInfo.find("name", name).firstResult();
    }

    /**
     * Relies on the unique constraint on payment_info.name instead of a separate count query.
     */
    @Transactional
    public PaymentInfo addUser(String name){
        PaymentInfo info = new PaymentInfo(name);

        try {
            info.persistAndFlush();
        } catch (PersistenceException e) {
            if (isConstraintViolation(e)) {
                throw new IllegalStateException("Username already exists!", e);
            }
            throw e;
        }

        return info;
    }

    private static boolean isConstraintViolation(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof ConstraintViolationException) {
                return true;
            }
        }
        return false;
    }

    public List<PaymentInfo> getAllPaymentInfos() {
        return PaymentInfo.list("order by name");
    }

}
