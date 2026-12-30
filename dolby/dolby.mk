#
# Dolby Atmos (DAX3 por software) con la app LunarisDolby.
# Los blobs y la app vienen de hardware/dolby (Tsaritsa-Prjkt/android_hardware_dolby).
# No incluye Dolby Vision ni Spatializer.
#

DOLBY_PATH := hardware/dolby

PRODUCT_SOONG_NAMESPACES += \
    $(DOLBY_PATH) \
    $(LOCAL_PATH)/c2

# umi ya instala su propio DSPVolumeSynchronizer (device/xiaomi/umi/dsp_volume_synchronizer)
# AOSPA ya define libcodec2_hidl_shim en hardware/lineage/compat
PRODUCT_SOURCE_ROOT_DIRS += \
    -$(DOLBY_PATH)/DSPVolumeSynchronizer \
    -$(DOLBY_PATH)/shim

# App
PRODUCT_PACKAGES += \
    LunarisDolby

# Efecto y servicio DMS
PRODUCT_PACKAGES += \
    init.dolby.rc \
    libswdap \
    vendor.dolby.hardware.dms@2.0-impl \
    vendor.dolby.hardware.dms@2.0-service \
    vendor.dolby.hardware.dms@2.0-service.xml

PRODUCT_COPY_FILES += \
    $(DOLBY_PATH)/proprietary/vendor/etc/dolby/dax-default.xml:$(TARGET_COPY_OUT_VENDOR)/etc/dolby/dax-default.xml \
    $(DOLBY_PATH)/proprietary/vendor/etc/init/vendor.dolby.hardware.dms@2.0-service.rc:$(TARGET_COPY_OUT_VENDOR)/etc/init/vendor.dolby.hardware.dms@2.0-service.rc

PRODUCT_VENDOR_PROPERTIES += \
    ro.vendor.dolby.dax.version=DAX3_3.7.0.8_r1

# Decodificadores AC-3 y E-AC-3 (JOC).
# AC-4 no se declara en media_codecs_dolby_audio.xml: entrega silencio y cierra el servicio (SIGSEGV).
# El servicio se compila en dolby/c2: el precompilado reserva un tamano fijo (264 bytes) para
# ComponentStore y corrompe la memoria si libcodec2_hidl de la ROM necesita mas.
# libcodec2_soft_ac4dec tiene que seguir instalada: libcodec2_store_dolby aborta si no puede abrirla.
PRODUCT_PACKAGES += \
    libcodec2_soft_ac4dec \
    libcodec2_soft_ddpdec \
    libcodec2_store_dolby \
    vendor.dolby.media.c2.xml \
    vendor.dolby.media.c2@1.0-service.sm8250

PRODUCT_COPY_FILES += \
    $(LOCAL_PATH)/media_codecs_dolby_audio.xml:$(TARGET_COPY_OUT_VENDOR)/etc/media_codecs_dolby_audio.xml
