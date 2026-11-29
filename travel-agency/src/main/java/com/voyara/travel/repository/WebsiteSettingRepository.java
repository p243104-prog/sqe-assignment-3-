package com.voyara.travel.repository;

import com.voyara.travel.entity.WebsiteSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WebsiteSettingRepository extends JpaRepository<WebsiteSetting, Long> {

    Optional<WebsiteSetting> findBySettingKey(String settingKey);
}
