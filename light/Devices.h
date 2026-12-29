/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

#pragma once

#include <devices/LedDevice.h>
#include <models/IDumpable.h>

#include <cstdint>

namespace aidl {
namespace android {
namespace hardware {
namespace light {

class Devices : public IDumpable {
  public:
    Devices();

    void dump(int fd) const override;

    bool hasBacklightDevices() const;

    void setBacklightColor(uint32_t color);

  private:
    // Backlight
    LedDevice mWhiteBacklight;
    LedDevice mAmberBacklight;
    bool mHasBacklightDevices;
};

}  // namespace light
}  // namespace hardware
}  // namespace android
}  // namespace aidl
