package com.btg.pactual.funds.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.btg.pactual.funds.domain.Fund;
import com.btg.pactual.funds.domain.NotificationPreference;
import com.btg.pactual.funds.domain.UserAccount;

@Service
public class LoggingNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(LoggingNotificationService.class);

    @Override
    public void notifySubscriptionOpened(UserAccount user, Fund fund) {
        NotificationPreference pref = user.getNotificationPreference();
        if (pref == NotificationPreference.EMAIL) {
            log.info("[NOTIFICATION:EMAIL] to={} subject=Apertura fondo body=Fondo {} vinculado por COP {}",
                    user.getEmail(), fund.getName(), fund.getMinimumAmountCop());
        } else if (pref == NotificationPreference.SMS) {
            log.info(
                    "[NOTIFICATION:SMS] to={} email={} message=Apertura en fondo {} por COP {}",
                    user.getPhoneE164() != null ? user.getPhoneE164() : "(sin número)",
                    user.getEmail(),
                    fund.getName(),
                    fund.getMinimumAmountCop());
        }
    }
}
