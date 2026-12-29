
package com.swiftbite.order_service.service;

import com.swiftbite.order_service.entity.CommissionSetting;
import com.swiftbite.order_service.repository.CommissionSettingRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class CommissionService {

    private static final Long SETTING_ID = 1L;

    private static final BigDecimal DEFAULT_RATE =
            new BigDecimal("10.00");

    private final CommissionSettingRepository repository;

    public CommissionService(CommissionSettingRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public BigDecimal getCurrentCommissionRate() {

        CommissionSetting setting = repository.findById(SETTING_ID)
                .orElseGet(() -> {

                    CommissionSetting newSetting =
                            new CommissionSetting();

                    newSetting.setId(SETTING_ID);
                    newSetting.setCommissionRate(DEFAULT_RATE);

                    return repository.save(newSetting);
                });

        return setting.getCommissionRate();
    }

    @Transactional(readOnly = true)
    public CommissionSetting getSettings() {

        return repository.findById(SETTING_ID)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Commission settings not initialized"
                        )
                );
    }

    @Transactional
    public CommissionSetting updateCommissionRate(
            BigDecimal commissionRate
    ) {

        if (commissionRate == null ||
                commissionRate.compareTo(BigDecimal.ZERO) < 0 ||
                commissionRate.compareTo(new BigDecimal("100")) > 0) {

            throw new IllegalArgumentException(
                    "Commission rate must be between 0 and 100"
            );
        }

        CommissionSetting setting = repository.findById(SETTING_ID)
                .orElseGet(() -> {

                    CommissionSetting newSetting =
                            new CommissionSetting();

                    newSetting.setId(SETTING_ID);
                    return newSetting;
                });

        setting.setCommissionRate(commissionRate);

        return repository.save(setting);
    }
}
