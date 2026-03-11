package com.example.mqtt.devicecore.service;

import com.example.mqtt.devicecore.api.dto.DeviceDTO;
import org.springframework.stereotype.Service;

@Service
public class DeviceService {
  public DeviceDTO findByDeviceId(String deviceId) {
    // TODO: 查询 MySQL
    DeviceDTO device = new DeviceDTO();
    device.setDeviceId(deviceId);
    device.setStatus("ONLINE");
    device.setProductKey("EBIKE");
    return device;
  }
}
