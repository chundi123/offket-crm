package com.offket.crm.serviceimpl;

import com.offket.crm.model.Setting;
import com.offket.crm.repository.SettingRepository;
import com.offket.crm.service.SettingService;
import com.offket.crm.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class SettingServiceImpl implements SettingService {

    private static final Logger logger = LoggerFactory.getLogger(SettingServiceImpl.class);

    private final SettingRepository settingRepository;

    public SettingServiceImpl(SettingRepository settingRepository) {
        this.settingRepository = settingRepository;
    }

    @Override
    public Setting createSetting(Setting setting) {
        Setting saved = settingRepository.save(setting);
        logger.info("Created setting: {}", saved.getKey());
        return saved;
    }

    @Override
    public Setting getSettingById(Long id) {
        return settingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Setting not found with id: " + id));
    }

    @Override
    public Page<Setting> getAllSettings(Pageable pageable) {
        return settingRepository.findAll(pageable);
    }

    @Override
    public Setting updateSetting(Long id, Setting updatedSetting) {
        Setting setting = getSettingById(id);
        setting.setKey(updatedSetting.getKey());
        setting.setValue(updatedSetting.getValue());
        setting.setDescription(updatedSetting.getDescription());
        Setting saved = settingRepository.save(setting);
        logger.info("Updated setting: {}", saved.getKey());
        return saved;
    }

    @Override
    public void deleteSetting(Long id) {
        Setting setting = getSettingById(id);
        settingRepository.delete(setting);
        logger.info("Deleted setting: {}", id);
    }
}