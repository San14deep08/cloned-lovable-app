package com.sandeep.lovable_clone.service;

import com.sandeep.lovable_clone.dto.subscription.CheckoutRequest;
import com.sandeep.lovable_clone.dto.subscription.CheckoutResponse;
import com.sandeep.lovable_clone.dto.subscription.PortalResponse;
import com.stripe.model.StripeObject;
import org.apache.coyote.BadRequestException;

import java.util.Map;

public interface PaymentProcessor {

    CheckoutResponse createCheckoutSessionUrl(CheckoutRequest request);

    PortalResponse openCustomerPortal() throws BadRequestException;

    void handleWebhookEvent(String type, StripeObject stripeObject, Map<String, String> metadata);
}
