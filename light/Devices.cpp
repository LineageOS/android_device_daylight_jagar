/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

#include <Devices.h>

#define LOG_TAG "Devices"

#include <android-base/logging.h>
#include <models/Color.h>

#include <algorithm>

namespace aidl {
namespace android {
namespace hardware {
namespace light {

static constexpr uint32_t kMaxShare = 0xFF;

Devices::Devices()
    : mWhiteBacklight("lcd-backlight"),
      mAmberBacklight("lcd-backlight-amber"),
      mHasBacklightDevices(mWhiteBacklight.isOk() && mAmberBacklight.isOk()) {
    if (!mHasBacklightDevices) {
        LOG(ERROR) << "Backlight devices not found";
    }
}

bool Devices::hasBacklightDevices() const {
    return mHasBacklightDevices;
}

void Devices::setBacklightColor(uint32_t color) {
    const uint32_t whiteShare = color >> 24;
    const uint32_t brightness = Color(color | 0xFF000000).toBrightness();

    uint32_t white = 0;
    uint32_t amber = 0;
    if (brightness > 0) {
        // Level 1 keeps a channel powered without visible light, matching the stock HAL.
        white = std::max(brightness * whiteShare / kMaxShare, 1u);
        amber = std::max(brightness - white, 1u);
    }

    mWhiteBacklight.setBrightness(white);
    mAmberBacklight.setBrightness(amber);
}

void Devices::dump(int fd) const {
    dprintf(fd, "Backlight LED devices:\n");
    for (const auto* device : {&mWhiteBacklight, &mAmberBacklight}) {
        dprintf(fd, "- ");
        device->dump(fd);
        dprintf(fd, "\n");
    }
}

}  // namespace light
}  // namespace hardware
}  // namespace android
}  // namespace aidl
