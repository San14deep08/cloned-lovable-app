package com.sandeep.lovable_clone.controller;

import com.sandeep.lovable_clone.dto.subscription.*;
import com.sandeep.lovable_clone.service.PaymentProcessor;
import com.sandeep.lovable_clone.service.PlanService;
import com.sandeep.lovable_clone.service.SubscriptionService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BillingController {

   final  PlanService planService;
   final  SubscriptionService subscriptionService;
   final  PaymentProcessor paymentProcessor;

    @Value("${stripe.webhook.secret}")
    String webhookSecretKey;

    @GetMapping("/api/plans")
    public ResponseEntity<List<PlanResponse>>getAllPlans(){
        return ResponseEntity.ok(planService.getAllActivePlans());
    }

    @GetMapping("/api/me/subscription")
    public ResponseEntity<SubscriptionResponse>getMySubscription(){

        return ResponseEntity.ok(subscriptionService.getCurrentSubscription());
    }

    @PostMapping(path = "/api/payments/checkout")
    public ResponseEntity<CheckoutResponse>createCheckoutResponse(
            @RequestBody CheckoutRequest request
    ){

        System.out.println("received checkout request");
        return ResponseEntity.ok(paymentProcessor.createCheckoutSessionUrl(request));

    }

    @PostMapping("/api/payments/portal")
    public ResponseEntity<PortalResponse>openCustomerPortal(){

        return ResponseEntity.ok(paymentProcessor.openCustomerPortal());
    }

    @PostMapping(path = "/webhooks/payment")
    public ResponseEntity<String> handlePaymentWebhooks(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature")
            String sigHeader
    ){
        try {
            Event event= Webhook.constructEvent(payload,sigHeader,webhookSecretKey);
            EventDataObjectDeserializer deserializer= event.getDataObjectDeserializer();
            StripeObject stripeObject=null;

            if (deserializer.getObject().isPresent()) {
                stripeObject = deserializer.getObject().get();
            }else {
                //fallback : deserialize from raw JSON
                try {
                    stripeObject = deserializer.deserializeUnsafe();
                    if (stripeObject == null) {
                        log.warn("Failed to deserialize stripeObject from event {}",event.getType());
                    }
                } catch (Exception e) {
                    log.error("Unsafe deserialization failed for event {}: {}",event.getType(),e.getMessage());
                    return  ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Deserialization failed for event "+event.getType());
                }
            }
            //Now extract metadata only if it's a Checkout Session

            Map<String,String>metadata=new HashMap<>();
            if (stripeObject instanceof Session session){
                metadata=session.getMetadata();
            }

            //pass to your processor
            paymentProcessor.handleWebhookEvent(event.getType(),stripeObject,metadata);
            return ResponseEntity.ok(). build();
        } catch (SignatureVerificationException e) {
            throw new RuntimeException(e);
        }
    }

}
