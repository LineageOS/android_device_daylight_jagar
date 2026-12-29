/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

#pragma once

#include <models/IDumpable.h>

namespace aidl {
namespace android {
namespace hardware {
namespace light {

/**
 * Interface for light devices.
 */
class IDevice : public IDumpable {
  public:
    virtual ~IDevice() = default;

    /**
     * Return whether this device exists and is functioning correctly.
     */
    virtual bool isOk() const = 0;
};

}  // namespace light
}  // namespace hardware
}  // namespace android
}  // namespace aidl
