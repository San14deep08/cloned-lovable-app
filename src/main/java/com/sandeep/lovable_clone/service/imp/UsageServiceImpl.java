package com.sandeep.lovable_clone.service.imp;

import com.sandeep.lovable_clone.dto.subscription.PlanLimitsResponse;
import com.sandeep.lovable_clone.dto.subscription.UsageTodayResponse;
import com.sandeep.lovable_clone.service.UsageService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal=true)
public class UsageServiceImpl implements UsageService {
    @Override
    public UsageTodayResponse getTodayUsageOfUser(Long userId) {
        return null;
    }

    @Override
    public PlanLimitsResponse getCurrentSubscriptionLimitsOfUser(Long userId) {
        return null;
    }
}
