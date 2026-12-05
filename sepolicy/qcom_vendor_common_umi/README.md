# UMI snapshot of AOSPA common vendor policy

Source: device/qcom/common/sepolicy/generic/vendor/common at local project
revision 5b7ff1d0c627d0659dcc113bff92cae0bbf4ea85. That shared checkout is
read-only. The 55 policy files here were copied byte for byte; the source
vndservice_contexts is intentionally excluded.

BoardConfigCommon.mk substitutes only this source directory. The QMS vendor
Binder context is supplied by ../vendor/vndservice_contexts, with its separate
type in ../vendor/qms_compat.te. Ordinary Binder retains vendor_qms_service.

Public precedent for separating the service-manager namespaces:
https://github.com/KleeUI/android_device_xiaomi_cupid/commit/1fd74ff16b57bb9898fb54b329ebc83629d1a4ac

Validation: vndservice_contexts_test and sepolicy_test passed for pa_umi-userdebug
on 2026-10-02 (return code 0). This does not establish that the QMS daemon is
present or working on the device.

When updating upstream, review the snapshot against the new source revision
and preserve the single QMS mapping in each service-manager namespace. Do not
include the source and snapshot directories together.
