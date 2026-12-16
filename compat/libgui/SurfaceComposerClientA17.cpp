/*
 * Android 17 compatibility bridge for legacy vendor WFD blobs.
 *
 * Legacy ABI:
 * createVirtualDisplay(string, bool, bool, string, float)
 *
 * Android 17 ABI:
 * createVirtualDisplay(string, bool, bool, string, uid_t, float)
 */

#include <binder/IBinder.h>
#include <sys/types.h>

#include <string>

namespace android {
namespace SurfaceComposerClient {

// Android 17 implementation provided by libgui.
sp<IBinder> createVirtualDisplay(
        const std::string& displayName,
        bool isSecure,
        bool optimizeForPower,
        const std::string& uniqueId,
        uid_t ownerUid,
        float requestedRefreshRate);

// Legacy ABI expected by Qualcomm WFD blobs.
sp<IBinder> createVirtualDisplay(
        const std::string& displayName,
        bool isSecure,
        bool optimizeForPower,
        const std::string& uniqueId,
        float requestedRefreshRate) {
    return createVirtualDisplay(
            displayName,
            isSecure,
            optimizeForPower,
            uniqueId,
            static_cast<uid_t>(-1),
            requestedRefreshRate);
}

}  // namespace SurfaceComposerClient
}  // namespace android
