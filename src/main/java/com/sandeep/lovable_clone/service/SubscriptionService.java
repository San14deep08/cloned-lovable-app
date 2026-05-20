package com.sandeep.lovable_clone.service;

import com.sandeep.lovable_clone.dto.subscription.CheckoutRequest;
import com.sandeep.lovable_clone.dto.subscription.CheckoutResponse;
import com.sandeep.lovable_clone.dto.subscription.PortalResponse;
import com.sandeep.lovable_clone.dto.subscription.SubscriptionResponse;
import com.sandeep.lovable_clone.enums.SubscriptionStatus;
import org.jspecify.annotations.Nullable;

import java.time.Instant;

public interface SubscriptionService {

    SubscriptionResponse getCurrentSubscription();


    void activateSubscription( Long planId, String subscriptionId, String customerId);

    void updateSubscription(String gatewaySubscriptionId, SubscriptionStatus status, Instant periodStart, Instant periodEnd, Boolean cancelAtPeriodEnd, Long planId);

    void cancelSubscription(String gatewaySubscriptionId);

    void renewSubscriptionPeriod(String subId, Instant periodStart, Instant periodEnd);

    void markSubscriptionPastDue(String subId);


    boolean canCreateNewProject();
}
