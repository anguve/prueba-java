package com.btg.pactual.funds.notification;

import com.btg.pactual.funds.domain.Fund;
import com.btg.pactual.funds.domain.UserAccount;

public interface NotificationService {

    void notifySubscriptionOpened(UserAccount user, Fund fund);
}
