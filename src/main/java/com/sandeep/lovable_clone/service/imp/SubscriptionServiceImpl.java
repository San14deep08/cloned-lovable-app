package com.sandeep.lovable_clone.service.imp;

import com.sandeep.lovable_clone.dto.subscription.CheckoutRequest;
import com.sandeep.lovable_clone.dto.subscription.CheckoutResponse;
import com.sandeep.lovable_clone.dto.subscription.PortalResponse;
import com.sandeep.lovable_clone.dto.subscription.SubscriptionResponse;
import com.sandeep.lovable_clone.entity.Plan;
import com.sandeep.lovable_clone.entity.Subscription;
import com.sandeep.lovable_clone.entity.User;
import com.sandeep.lovable_clone.enums.SubscriptionStatus;
import com.sandeep.lovable_clone.error.ResourceNotFoundException;
import com.sandeep.lovable_clone.mapper.SubscriptionMapper;
import com.sandeep.lovable_clone.repository.PlanRepository;
import com.sandeep.lovable_clone.repository.ProjectMemberRepository;
import com.sandeep.lovable_clone.repository.SubscriptionRepository;
import com.sandeep.lovable_clone.repository.UserRepository;
import com.sandeep.lovable_clone.security.AuthUtil;
import com.sandeep.lovable_clone.service.SubscriptionService;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;

@Service
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal=true)

public class SubscriptionServiceImpl implements SubscriptionService {

    private static final Logger log = LoggerFactory.getLogger(SubscriptionServiceImpl.class);
    AuthUtil authUtil;
    SubscriptionRepository subscriptionRepository;
    SubscriptionMapper subscriptionMapper;
    UserRepository userRepository;
    PlanRepository planRepository;
    ProjectMemberRepository projectMemberRepository;


    @Override
    public SubscriptionResponse getCurrentSubscription() {
       Long userId = authUtil.getCurrentUserId();

       var currentSubscriptions= subscriptionRepository.findByUserIdAndStatusIn(userId, Set.of(
               SubscriptionStatus.ACTIVE,SubscriptionStatus.TRIALING,
               SubscriptionStatus.PAST_DUE
       )).orElse(new Subscription());

       return subscriptionMapper.toSubscriptionResponse(currentSubscriptions);
    }

    @Override
    public void activateSubscription( Long planId, String subscriptionId, String customerId) {
        Long userId = authUtil.getCurrentUserId();
        boolean exists= subscriptionRepository.existsByStripeSubscriptionId(subscriptionId);
        if (exists)
            return;
        User user=getUser(userId);
        Plan plan=getPlan(planId);

        Subscription subscription=Subscription.builder()
                .user(user)
                .plan(plan)
                .stripeSubscriptionId(subscriptionId)
                .status(SubscriptionStatus.INCOMPLETE)
                .build();

        subscriptionRepository.save(subscription);

    }

    @Override
    @Transactional
    public void updateSubscription(String gatewaySubscriptionId, SubscriptionStatus status, Instant periodStart, Instant periodEnd,
                                   Boolean cancelAtPeriodEnd, Long planId) {
        Subscription subscription= getSubscription(gatewaySubscriptionId);

        boolean isSubscriptionUpdated=false;

        if (status!=null && !subscription.getStatus().equals(status)) {
            subscription.setStatus(status);
            isSubscriptionUpdated=true;
        }

        if (periodStart!=null && !subscription.getCurrentPeriodStart().equals(periodStart)) {
            subscription.setCurrentPeriodStart(periodStart);
            isSubscriptionUpdated=true;
        }

        if (periodEnd!=null && !subscription.getCurrentPeriodEnd().equals(periodEnd)) {
            subscription.setCancelAtPeriodEnd(cancelAtPeriodEnd);
            isSubscriptionUpdated=true;
        }

        if (cancelAtPeriodEnd!=null && !subscription.getCurrentPeriodEnd().equals(periodEnd)) {
            subscription.setCurrentPeriodEnd(periodEnd);
            isSubscriptionUpdated=true;
        }

        if (planId!=null && !planId.equals(subscription.getPlan().getId())){
            Plan newPlan= getPlan(planId);
            subscription.setPlan(newPlan);
            isSubscriptionUpdated=true;
        }

        if (isSubscriptionUpdated) {
            log.debug("Subscription updated subscriptionId: {}",gatewaySubscriptionId);
            subscriptionRepository.save(subscription);
        }


    }

    @Override
    public void cancelSubscription(String gatewaySubscriptionId) {
        Subscription subscription= getSubscription(gatewaySubscriptionId);
        subscription.setStatus(SubscriptionStatus.CANCELED);
        subscriptionRepository.save(subscription);

    }

    @Override
    public void renewSubscriptionPeriod(String gatewaySubscriptionId, Instant periodStart, Instant periodEnd) {
            Subscription subscription= getSubscription(gatewaySubscriptionId);
            Instant newStart=periodStart!=null?periodStart:subscription.getCurrentPeriodEnd();
            subscription.setCurrentPeriodStart(newStart);
            subscription.setCurrentPeriodEnd(periodEnd);

            if (subscription.getStatus() == SubscriptionStatus.PAST_DUE || subscription.getStatus() == SubscriptionStatus.INCOMPLETE)
                subscription.setStatus(SubscriptionStatus.ACTIVE);

            subscriptionRepository.save(subscription);
}


    @Override
    public void markSubscriptionPastDue(String gatewaySubscriptionId) {
        Subscription subscription= getSubscription(gatewaySubscriptionId);

        if (subscription.getStatus() == SubscriptionStatus.PAST_DUE){
            log.debug("Already past due subscription: {}",gatewaySubscriptionId);
            return;
        }
        subscription.setStatus(SubscriptionStatus.PAST_DUE);
        subscriptionRepository.save(subscription);

        //Notify Subscriber that you failed to make the payment
    }

    private final Integer FREE_TIER_PROJECTS_ALLOWED=1;

    @Override
    public boolean canCreateNewProject() {
        Long userId=authUtil.getCurrentUserId();
        SubscriptionResponse currentSubscription=getCurrentSubscription();

        int countOfOwnerProject=projectMemberRepository.countProjectOwnedByUser(userId);

        if (currentSubscription.plan()==null)
            return countOfOwnerProject< FREE_TIER_PROJECTS_ALLOWED;


        return countOfOwnerProject< currentSubscription.plan().maxProjects();
    }

    //utilities methods

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found",userId.toString()));
    }
    
    private Plan getPlan(Long planId) {
        return planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found",planId.toString()));
    }

    //utility function
    private Subscription getSubscription(String gatewaySubscriptionId ) {
        return subscriptionRepository.findByStripeSubscriptionsId(gatewaySubscriptionId)
                .orElseThrow(()->new ResourceNotFoundException("Not Found",gatewaySubscriptionId));

    }
}
