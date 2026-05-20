package com.sandeep.lovable_clone.service.imp;

import com.sandeep.lovable_clone.dto.subscription.PlanResponse;
import com.sandeep.lovable_clone.service.PlanService;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal=true)
public class PlanServiceImpl implements PlanService {
    @Override
    public List<PlanResponse> getAllActivePlans() {
        return List.of();
    }
}
