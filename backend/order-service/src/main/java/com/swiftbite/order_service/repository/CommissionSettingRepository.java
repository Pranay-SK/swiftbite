
package com.swiftbite.order_service.repository;

import com.swiftbite.order_service.entity.CommissionSetting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommissionSettingRepository
        extends JpaRepository<CommissionSetting, Long> {
}
