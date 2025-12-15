package com.offket.crm.service;

import com.offket.crm.model.Setting;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SettingService {
    Setting createSetting(Setting setting);
    Setting getSettingById(Long id);
    Page<Setting> getAllSettings(Pageable pageable);
    Setting updateSetting(Long id, Setting setting);
    void deleteSetting(Long id);
}