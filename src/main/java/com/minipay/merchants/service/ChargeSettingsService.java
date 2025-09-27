package com.minipay.merchants.service;

import com.minipay.merchants.api.dto.ChargeSettingsRequest;
import com.minipay.merchants.api.dto.ChargeSettingsResponse;

public interface ChargeSettingsService {
    ChargeSettingsResponse updateChargeSettings(String merchantId, ChargeSettingsRequest request);
    ChargeSettingsResponse getChargeSettings(String merchantId);
}

