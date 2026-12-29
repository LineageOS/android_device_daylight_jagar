/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

#include <Utils.h>

namespace aidl {
namespace android {
namespace hardware {
namespace light {

uint32_t scaleBrightness(uint8_t brightness, uint32_t maxBrightness) {
    return brightness * maxBrightness / 0xFF;
}

}  // namespace light
}  // namespace hardware
}  // namespace android
}  // namespace aidl
