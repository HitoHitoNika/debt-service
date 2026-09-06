package de.hitohitonika.debt.db;

import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PaymentInfoService {
    private final BigDecimal costPerUser = new BigDecimal("5.60");

    @Scheduled(cron = "0 0 1 1 * ?")
    @Transactional
    public void incrementDebt(){
        PaymentInfo.update("debt = debt + ?1", costPerUser);
    }

    @Transactional
    public PaymentInfo payDebt(String name, BigDecimal amount) {
        Optional<PaymentInfo> paymentInfo = PaymentInfo.find("name", name).firstResultOptional();

        if (paymentInfo.isPresent()) {
            PaymentInfo info = paymentInfo.get();
            info.debt = info.debt.subtract(amount);
            info.persist();
            return info;
        }

        return null;
    }

    @Transactional
    public PaymentInfo addUser(String name){

        if (PaymentInfo.count("name", name) > 0) {
            throw new IllegalStateException("Username already exists!");
        }

        PaymentInfo info = new PaymentInfo(name);

        info.persist();

        return info;
    }

    public List<PaymentInfo> getAllPaymentInfos() {
        return PaymentInfo.findAll().list();
    }

}
