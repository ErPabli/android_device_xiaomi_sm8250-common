# CLO-UMI-03: registro de relevo a ChatGPT

Actualizado: 2026-10-02. Workspace: /home/pablo/aospa.
Proyecto: AOSPA Calcite / Android 17, Xiaomi Mi 10 umi, SM8250.

## Instrucción para el siguiente chat

Continúa el bring-up a partir de este registro. No repitas pruebas ya aprobadas sin una causa nueva. Investiga implementaciones públicas antes de proponer cambios. Separa evidencia, hipótesis y propuesta. Preserva los cambios locales preexistentes. Da comandos cortos, no interactivos, con salida resumida y logs para salidas largas. No uses exit, heredocs, clean/installclean, repo sync, reset/restore destructivos ni compilación completa sin autorización expresa. El usuario quiere avanzar y detenerse sólo cuando tenga que decidir.

## Permisos y límites

AGENTS.md en la raíz es la autoridad local. Repos propios permitidos: device/xiaomi/umi, device/xiaomi/sm8250-common, kernel/xiaomi/sm8250, vendor/xiaomi/umi, vendor/xiaomi/sm8250-common. El usuario autorizó un sexto: vendor/qcom/opensource/audio-hal/primary-hal, exclusivamente como fork gpablo1/android_hardware_qcom_audio. También autorizó su override .repo/local_manifests/zz-umi-audio.xml. El usuario también autorizó un séptimo: hardware/interfaces, exclusivamente gpablo1/android_hardware_interfaces, con override .repo/local_manifests/zz-umi-interfaces.xml. Todo otro repo compartido sigue siendo sólo lectura. No extender esta excepción por analogía.

La extensión quedó escrita en /home/pablo/aospa/AGENTS.md. Backup previo: /tmp/umi_audio_fork_AGENTS.before.md. No se hizo repo sync ni compilación completa. Sólo se publicaron commits de los forks de audio e interfaces; los cambios del árbol Xiaomi siguen locales y NO se han publicado.

## Alcance de la historia recuperada

Se recuperaron los últimos intercambios disponibles de CLO-UMI-03; no todos los adjuntos ni toda la investigación histórica. PATCH75: colisión gps.conf reportada resuelta. PATCH76: variantes de policy fallaron por visibilidad. PATCH77: espejo anterior falló por tipos duplicados. No asumir que este documento reemplaza los adjuntos históricos no recuperados.

## 1. SELinux DSP: aplicado y validado

Evidencia: QCOM policy se incluía desde BoardConfig del dispositivo y nuevamente desde BoardConfigQcom de AOSPA. Una regla product-private usaba vendor_hal_dspmanager sin visibilidad adecuada. Precedente público: revert CLO/LOS-x-CLO f6153de83168100ea4dcd8a109d3bb204abd9f1a4, que elimina generic/product/private/isolated_compute_app.te.

Cambio propio en BoardConfigCommon.mk: TARGET_EXCLUDE_QCOM_SEPOLICY := true; inclusión explícita de device/qcom/sepolicy_vndr/SEPolicy.mk y device/qcom/common/sepolicy/SEPolicy.mk; filter-out de device/qcom/sepolicy/generic/product/private y sustitución por $(COMMON_PATH)/sepolicy/qcom_product_private_umi.

El espejo local contiene los otros 43 archivos, incluidos compat, idénticos al origen; excluye sólo isolated_compute_app.te. No se modificaron repos QCOM.

Validación: sepolicy_test RC0, 5:46. Log /tmp/umi_dsp_revert_validation.log. Soong confirma un solo product-private local y paths vendor QCOM/Xiaomi sin duplicación. Advertencia de atributo vacío isolated_compute_allowed_property_type manejada por IgnoreMissing, no fallo. Backup /tmp/umi_dsp_revert_BoardConfigCommon.before.mk.

## 2. Cabeceras UAPI de audio: aplicado y validado

Evidencia: HAL usa rutas antiguas KERNEL_OBJ, mientras el kernel exporta en out/target/product/umi/obj/kernel/xiaomi/sm8250/usr/audio/include/uapi. AUDIO_FEATURE_ENABLED_DLKM de BoardConfig termina sobrescrito false por configs/kona/kona.mk del HAL.

Solución: hook existente TARGET_BOARD_KERNEL_HEADERS += $(COMMON_PATH)/kernel-headers en BoardConfigCommon.mk. Se añadieron 11 headers originales y 11 limpiados por Bionic, en original-kernel-headers/ y kernel-headers/ del repo sm8250-common.

Headers: linux/msm_audio.h, msm_audio_aac.h, msm_audio_amrnb.h, msm_audio_amrwb.h, msm_audio_calibration.h, msm_audio_g711.h, msm_audio_qcp.h; sound/audio_effects.h, devdep_params.h, msmcal-hwdep.h, voice_params.h. Dependencias restantes disponibles en Bionic.

Precedentes AOSP/CodeAurora Qualcomm: msm8x74 commit 39122a9905ea437593ad4f5171683bcaafad156f; msm8x26 commit 8b098e346cf0899037c10e3a2e7846a7014f0f1f. AOSPA device/qcom/common/dlkm/kernel-platform.mk usa el mismo hook.

Generación con bionic/libc/kernel/tools/clean_header.py -u -k ORIGINAL -d LIMPIOS y nombres RELATIVOS. Usar nombres absolutos produjo una prueba incorrecta en /tmp que se detectó y corrigió; no afectó repos fuente.

Validación: clang -fsyntax-only de audio_hw.c RC0; m audio.primary.kona audio.primary.kona_32 libspkrprot -j8 RC0. Log /tmp/umi_audio_primary_spkr_validation.log. El target audio.primary.kona_64 no existe: usar nombre base para 64 bits y sufijo _32. Backup /tmp/umi_audio_headers_BoardConfig.before.mk. Propuesta /tmp/umi_audio_headers_proposal/.

## 3. Fork audio AAC: aplicado, publicado y validado

Evidencia: a2dp.c comparaba bt_decoder_format (codec_t) con AUDIO_FORMAT_AAC (audio_format_t); Clang rechazaba enum comparison en 32/64 bits. CODEC_TYPE_AAC conserva el mismo valor numérico. Precedente publicado:
https://github.com/iusmac/device_rova/blob/7f380422879e8bacd2fafd29c07c0ee595af2016/qcom-caf/audio/hal/audio_extn/a2dp.c

El usuario rechazó modificar repos ajenos y autorizó crear el sexto repo propio y configuración reproducible.

Fork: https://github.com/gpablo1/android_hardware_qcom_audio/tree/umi-calcite
Base upstream AOSPA vauxite-865: 91593d01f665f159fc3974379e69f1b76ca274c1 (último commit de esa rama observado: diciembre 2023; otras ramas del repo sí tienen actividad).
Commit fuente: abcbe2ae24212c54ddfd80e3480553e5b72293a9.
Cambio único en hal/audio_extn/a2dp.c: AUDIO_FORMAT_AAC -> CODEC_TYPE_AAC en comparación del decoder.
Commit documentación: 5ab59bd, rama umi-calcite publicada; umi/manifest.xml y umi/README.md.

Configuración canónica:
https://github.com/gpablo1/android_hardware_qcom_audio/tree/umi-calcite/umi

Instalada en .repo/local_manifests/zz-umi-audio.xml. Define remoto umi-audio con fetch https://github.com/, elimina proyecto AOSPA/android_hardware_qcom_audio y añade gpablo1/android_hardware_qcom_audio al mismo path, revision abcbe2ae24212c54ddfd80e3480553e5b72293a9 y upstream umi-calcite. Se conservó baristablend.xml intacto. repo manifest confirmó exactamente un proyecto audio propio con ese SHA. Manifest efectivo: /tmp/umi_audio_effective_manifest.xml.

Checkout local audio limpio, HEAD detached abcbe2a. Remoto aospa conservado; remoto umi-fork apunta al propio. Commit importado desde /tmp/umi_audio_fork sin repo sync. Clon de preparación /tmp/umi_audio_fork limpio; contiene los dos commits publicados.

Validación: m liba2dpoffload liba2dpoffload_32 -j8 RC0, 05:31; compiló, enlazó e instaló ambas arquitecturas. Log /tmp/umi_audio_fork_validation.log. La configuración documental está en el commit posterior, pero el manifest fija deliberadamente sólo el commit fuente. En servidor nuevo obtener el XML desde rama umi-calcite antes del sync. Esto reproduce audio, NO fija toda la ROM ni guarda los otros cambios locales.

## 4. Comprobaciones no audio y pendientes reales

Comando ya ejecutado: m check-vintf-all platform-bootclasspath vndservice_contexts_test vendor_service_contexts_test -j8 -k0. Duración 11:44. Log /tmp/umi_non_audio_checks.log.
Pasaron platform-bootclasspath y vendor_service_contexts_test.
Fallaron vndservice_contexts_test y check-vintf-all. No repetir los targets aprobados sin cambio relevante.

### QMS: adaptación aplicada y validada

Error checkfc: vendor_qms_service no pertenece a vndservice_manager_type. Mapping heredado de device/qcom/common/sepolicy/generic/vendor/common/vndservice_contexts: vendor.qti.data.qmsservice.IQmsService -> vendor_qms_service. Tipo en device/qcom/sepolicy_vndr/generic/vendor/common/service.te es service_manager_type. service_contexts de ese mismo repo también usa el tipo para Binder ordinario. Añadir ambos atributos puede violar Treble; no hacerlo especulativamente.

Precedente público verificado:
https://github.com/KleeUI/android_device_xiaomi_cupid/commit/1fd74ff16b57bb9898fb54b329ebc83629d1a4ac
Crea vendor_qms_vndservice, vndservice_manager_type; allow vendor_qms vendor_qms_vndservice:service_manager { add find }; mapping IQmsService al tipo nuevo. Describe blob API32 que registra por vndservicemanager. NO se ha probado que UMI tenga ese blob: no aparecieron qms/mutualex en listas de extracción, módulos propios o module-info investigados.

En nuestro árbol ya hay mapping heredado, por lo que añadir otro mapping local generaría duplicación. La inclusión de device/qcom/common/sepolicy/SEPolicy.mk añade generic/vendor/common (56 archivos) como unidad. Aún falta establecer la adaptación mínima propia sin editar ese repo compartido. Adaptación aplicada después de continuar autorizado: BoardConfigCommon.mk filtra sólo device/qcom/common/sepolicy/generic/vendor/common y añade $(COMMON_PATH)/sepolicy/qcom_vendor_common_umi. Se copiaron 55 archivos idénticos al origen; se excluyó el vndservice_contexts heredado. El contexto nuevo se añadió al vndservice_contexts local y se creó sepolicy/vendor/qms_compat.te con tipo y allow separados del precedente Cupid. Soong confirma original ausente y mirror local una sola vez. Comparación byte a byte de las 55 copias aprobada. Runtime QMS en UMI sigue sin demostrar: el cambio corrige namespaces de policy heredada, no afirma presencia de un daemon.

Validación acotada lanzada: m vndservice_contexts_test sepolicy_test -j8; RC0, duración 07:36; log /tmp/umi_qms_validation.log. Backups /tmp/umi_qms_BoardConfig.before.mk y /tmp/umi_qms_vndservice_contexts.before. Ambos targets aprobados. Contextos generados confirman IQmsService -> vendor_qms_service en vendor_service_contexts y -> vendor_qms_vndservice en vndservice_contexts, una sola entrada por namespace. Nota de procedencia añadida en sepolicy/qcom_vendor_common_umi/README.md.

Nota de ownership: device/qcom/common tiene remoto umi-local file:///home/pablo/aospa_local_repos/android_device_qcom_common y HEAD 5b7ff1d, pero sigue prohibido modificarlo por regla expresa. No normalizar revisiones.

### VINTF: fork propio aplicado, publicado y validado

check_vintf_system denuncia definiciones HIDL ausentes que matrix6 referencia:
- android.hardware.automotive.sv@1.0::ISurroundViewService
- android.hardware.dumpstate@1.1::IDumpstateDevice
- android.hardware.input.classifier@1.0::IInputClassifier
- android.hardware.ir@1.0::IConsumerIr

Hallazgo preliminar del agente de auditoría: Calcite eliminó esas definiciones en hardware/interfaces y AOSPA conservó/restauró matrix6; no es simplemente un PRODUCT_PACKAGES faltante de UMI. Reportó commits de eliminación ir d8241bb3, dumpstate 97e6692f, classifier 5ab06c93, sv d5411978 y restauración matrix6 5ae5b68d. Después del aviso de límite del agente se verificaron por GitHub las identidades y títulos de los cuatro commits: d8241bb3e7ad6eaa02a5958f8c9e03e99aa98595 (Remove IR HIDL), 97e6692fa81fd6a5e610e91cd85fc8ff7ac54b19 (Remove HIDL dumpstate interface/VTS/default implementation), 5ab06c939659d299d41b253ff0df006b00c7bf16 (Remove input HAL), d5411978da2bb9ad0d8d71cb148c601c45c85d0b (Remove automotive.sv@1.0 HIDL HAL). API AOSPA confirma restauración matrix6 en 5ae5b68d41db5b3ae494aabaad1ee192a22d734a. Todavía falta revisión integral y solución pública aplicable. Verificación local: los cuatro directorios HIDL no existen y los cuatro nombres están en compatibility_matrix.6.xml. git show de esos SHAs falló porque el checkout es shallow (rev-parse confirmó true), no porque los commits públicos no existan. No se hizo fetch ni modificación. HEAD hardware/interfaces observado c0fa2c8, compatibility_matrices: Switch to t/5.4 for level 6.

Siguiente paso mínimo: comprobar removals y referencias reales, buscar implementación pública de compat/legacy desde repos propios; no borrar HALs del matrix ni cambiar repos compartidos para ocultar error. La matriz compartida permanece intacta. hardware/interfaces se cambió únicamente después de convertirse en el séptimo fork propio autorizado, como se detalla a continuación.

Propuesta concreta guardada: /tmp/umi_vintf_legacy_interfaces.patch (20 archivos, 2001 líneas añadidas): restaura 19 archivos originales (.hal/Android.bp) de IR1.0, dumpstate1.0/1.1, input.common1.0, input.classifier1.0 y automotive.sv1.0; añade 8 hashes originales eliminados de current.txt. Fuentes y padres en /tmp/umi_vintf_legacy_proposal/provenance.json. hidl-gen -Lhash pasó los seis paquetes y los 13 hashes generados coinciden con registros públicos (5 permanecían locales y 8 se recuperaron). git apply --check pasó, sin aplicar al árbol. Log /tmp/umi_vintf_legacy_hidl_validation.log. La primera prueba temporal falló por raíces solapadas android.hardware y graphics.common; se corrigió el ensayo copiando 3 headers .hal gráficos sólo a /tmp y usando raíz única. NO son parte del parche.

Se pidió autorización para un séptimo fork propio gpablo1/android_hardware_interfaces y override reproducible; el usuario respondió afirmativamente. Fork creado y commit fuente publicado: b738b163e417c4a162f1b3557037073a328a916b, base c0fa2c83463785fd25d6e6813934b7a3ed4dfa44, rama umi-calcite. Override instalado en .repo/local_manifests/zz-umi-interfaces.xml y excepción específica añadida a AGENTS.md (backup /tmp/umi_interfaces_AGENTS.before.md). Manifest efectivo comprobado con un único repo propio y SHA correcto: /tmp/umi_interfaces_effective_manifest.xml. Checkout hardware/interfaces limpio, detached b738b16, conserva aospa y añade umi-fork. Preparación /tmp/umi_interfaces_fork. HIDL syntax/hash no equivale a check-vintf-all: m check-vintf-all -j8 finalizó RC0, 09:14, resultado COMPATIBLE; log /tmp/umi_interfaces_vintf_validation.log. Configuración y procedencia canónica en umi/manifest.xml, umi/README.md y umi/provenance.json del fork; commit documental 9c2cd50. Enlace https://github.com/gpablo1/android_hardware_interfaces/tree/umi-calcite/umi . El manifest fija el commit fuente b738b163e417c4a162f1b3557037073a328a916b, no el documental posterior. La comprobación arrastró 3634 tareas de dependencias de particiones, sin iniciar el objetivo de ROM completa.

## Estado local y conservación

sm8250-common contiene muchos cambios previos no relacionados: Android.bp, config.fs, extract-files.py, framework_compatibility_matrix.xml, kona.mk, parts/Android.bp, proprietary-files-phone.txt, sepolicy/public/attributes, varias policies vendor y vendor.prop, además compat/. No incluirlos en commits masivos ni sobrescribirlos. Consultar git status/diff antes de cada cambio. Este registro también queda local, sin commit/push.

Los logs y backups /tmp son temporales: copiar los necesarios antes de cambiar servidor. Los headers y mirror SELinux están en el repo propio, pero todavía deben versionarse/publicarse con revisión del diff para garantizar reproducción completa.

## Crédito y continuidad

El asistente no dispone de herramienta de saldo de créditos de cuenta. No convertir tokens en un saldo inventado ni prometer vigilancia automática. Consultar https://chatgpt.com/codex/settings/usage. El 2026-10-02 el agente VINTF recibió un aviso de usage limit; el saldo exacto y alcance de esa limitación no son visibles. El usuario indicó que añadió crédito y quiere consumir lo restante para avanzar y luego continuar en ChatGPT normal. Mantener este registro actualizado después de cada resultado material, antes de agotar recursos. Posteriormente el usuario aportó captura del panel: 95 % restante del límite de 5 horas (reinicio 4 h 53 min), 99 % semanal (reinicio 6 d 23 h), 0 créditos adicionales, recarga automática desactivada. Esa captura es una referencia, no saldo actual automático. Hay cuota incluida disponible; no inferir agotamiento de cuenta del fallo anterior del agente.

## Plan de continuación

1. QMS y VINTF ya están resueltos y validados; no repetir sus targets salvo cambios relevantes.
2. El siguiente diagnóstico global sería compilar la ROM completa, que requiere autorización explícita y todavía no se ha iniciado.
3. Registrar todos los resultados, incluidos fallos y logs, aquí.
4. Revisar cambios Xiaomi pendientes y preparar su persistencia en GitHub sólo con autorización explícita para commit/push; ambos forks de audio e interfaces ya están publicados.
5. Compilación completa y pruebas runtime requieren autorización y no se han realizado en este tramo.

## Resumen al cierre de este tramo

Aprobados: sepolicy_test, vndservice_contexts_test, vendor_service_contexts_test (prueba previa), platform-bootclasspath (prueba previa), audio.primary.kona de 32/64 bits, libspkrprot, liba2dpoffload de 32/64 bits y check-vintf-all. Cambios Xiaomi propios y este registro siguen locales, sin commit/push. Los dos forks, commits de código y configuraciones reproducibles están publicados. No hay una compilación ni prueba dirigida activa al cerrar este tramo.

## Compilación completa autorizada e iniciada

El usuario autorizó explícitamente iniciar la compilación completa. Se comprobó rom-build.sh: objetivo habitual m otapackage. Inicio mediante source build/envsetup.sh, lunch aospa_umi-userdebug y m otapackage -j8, sin sync, clean ni installclean. La selección aospa_umi activa AOSPA_BUILD=umi, como el script oficial; algunas pruebas anteriores usaron alias pa_umi, que deja AOSPA_BUILD vacío, por lo que el build completo puede exponer diferencias de policy condicional.

Log /tmp/umi_full_rom_build.log; archivo de código final /tmp/umi_full_rom_build.result (se escribe al acabar). Estado previo sm8250-common guardado en /tmp/umi_full_build_sm8250_status.before.txt. Espacio inicial aproximado: 409 GB; RAM disponible 155 GiB. Resultado todavía pendiente; no afirmar OTA obtenida hasta completar.

### Resultado del primer intento completo

m otapackage -j8 terminó con RC1 a los 04:08, antes de comenzar las tareas de compilación de ROM. Ninja exige out/target/product/umi/obj/EXECUTABLES/updater_intermediates/updater para target_files ZIP, pero no hay regla. UMI no define TARGET_IS_VAB=true; BoardConfigCommon.mk selecciona AB_OTA_UPDATER=false. bootable/recovery/updater no existe; updater y libedify faltan de module-info. No es permiso de archivos ni fallo del compilador. Falta bootable/deprecated-ota en disco y en el manifest efectivo.

Se encontró implementación pública AOSPA/android_bootable_deprecated-ota, rama vauxite, SHA 951a7b93163bf46c424554a82dfb222b76d2e652. LineageOS mantiene el mismo componente para OTAs no A/B. Siguiente diagnóstico: reglas y dependencias del proyecto AOSPA antes de proponer incorporación reproducible en sólo lectura. No cambiar UMI a A/B, no borrar dependencia del empaquetado, no editar build/ o recovery/ para ocultar el error. Build completo ya no está activo.

### Propuesta concreta para updater: pendiente de decisión

Archivo revisable propio docs/zz-umi-deprecated-ota.xml: añade AOSPA/android_bootable_deprecated-ota en bootable/deprecated-ota, rama de referencia vauxite y revisión fija 951a7b93163bf46c424554a82dfb222b76d2e652. Proyecto upstream en sólo lectura, sin cambios ni fork; 66 archivos, 887101 bytes de blobs según árbol GitHub. updater/Android.mk define updater como ejecutable estático y usa la ruta habitual que espera build/make. edify y updater/applypatch Android.bp proveen las bibliotecas ausentes; las demás bibliotecas reales nombradas por Android.mk aparecen en module-info. La comprobación inicial de nombres por regex incluyó las palabras de comentarios library/libname/libraries/libs; no son dependencias de módulos.

XML parseado correctamente. No instalado en .repo, no clonado en el árbol, no tocado recovery/build. Se necesita autorizar la incorporación de esta dependencia upstream en sólo lectura y permitir exclusivamente .repo/local_manifests/zz-umi-deprecated-ota.xml. Después: importar ese SHA sin repo sync, validar m updater y reanudar m otapackage -j8. La compilación completa ya fue autorizada; no pedir esa autorización otra vez.

### Revisión del método OTA solicitada por el usuario

El usuario cuestionó añadir updater: pidió comprobar si AOSPA lo retiró por un nuevo método de instalación/actualización. NO autorizó instalar la dependencia. El XML continúa como propuesta, sin copiar a .repo, sin clonar proyecto y sin cambiar flags A/B.

Evidencia pública: AOSPA/manifest commit a4c99baed8ab23fe90424a88d6e7d53850332528 (system: Update to LA.QSSI.16.0.r1-06700-qssi.0) elimina bootable/deprecated-ota de aosp.xml y aospa.xml. Vauxite lo incluía; Calcite no. El mensaje no documenta que todos los dispositivos deban convertirse a A/B.

Evidencia actual del cliente OTA: packages/apps/ParanoidHub, checkout limpio c684b19b0039b596c44b622f379be7c762b55372. BuildInfo.kt lee ro.build.ab_update; install/UpdateInstaller.kt selecciona AbUpdateInstaller o NonAbUpdateInstaller. NonAbUpdateInstaller.kt llama RecoverySystem.installPackage. Por tanto Calcite conserva código de actualización no A/B, además de UpdateEngine para A/B. El ejecutable updater ausente es el backend que se mete en META-INF/com/google/android/update-binary del ZIP no A/B, no una prueba de que deba cambiarse la aplicación de actualización. bootable/recovery/install/install.cpp sigue extrayendo/ejecutando ese archivo.

Evidencia UMI: nuestro dispositivo no define TARGET_IS_VAB=true. El árbol oficial LineageOS/android_device_xiaomi_umi lineage-23.2 tampoco lo define; device.mk hereda sm8250-common/kona.mk. La rama VAB del común sí es usada explícitamente por LineageOS/android_device_xiaomi_alioth (TARGET_IS_VAB := true). No trasladar la bandera de alioth a UMI por compartir SoC. En el árbol común activarla cambia tamaño/layout de boot, vendor_boot, recovery, fstab, AVB y servicios boot control.

AOSP documenta que Virtual A/B requiere configuración A/B, particiones dinámicas, boot-control y adaptación device-specific: https://source.android.com/docs/core/ota/virtual_ab/implement . No se encontró implementación publicada de conversión UMI a VAB en esta investigación. La consulta directa al wiki install UMI falló por HTTP403; se consultó su fuente oficial en LineageOS/lineage_wiki/_data/devices/umi.yml (recovery_partition_name: recovery), sin inventar contenido inaccesible.

Conclusión acotada: la configuración actual exige updater para generar OTA no A/B. Reincorporar el componente publicado sería soporte legacy explícito, no una modernización. La ausencia en manifest común no demuestra una alternativa moderna usable por UMI; faltan evidencia de implementación UMI y de instalación para convertirlo. Antes de aplicar la propuesta, establecer con el usuario el método de instalación deseado a partir de evidencia del dispositivo, sin activar A/B ni editar repos compartidos sólo para superar Ninja.

### Investigación de alternativa y alcance de proyectos externos

El usuario recuerda que otro chat encontró una alternativa, probablemente CLO-UMI-03. codex_app read_thread devolvió sólo cinco intercambios recientes para CLO-UMI-01/02/03, nextCursor=null y hasMore=false; esos fragmentos no mencionan updater. No se pudo recuperar la afirmación anterior ni demostrar que fuera una solución válida de instalación OTA. No pedir nuevamente todo el historial; un fragmento concreto bastaría si el usuario lo encuentra.

La propuesta updater actual NO requiere parchear código de build/, recovery/ ni otro repo externo. Añade el upstream AOSPA/android_bootable_deprecated-ota intacto en bootable/deprecated-ota y fija su revisión mediante el XML propuesto. Requiere autorizar esa nueva dependencia de sólo lectura y el override adicional. Aún falta validar m updater con Calcite; la auditoría de nombres de bibliotecas no verifica compatibilidad de APIs de C++. Sigue sin instalarse.

Precedente público verificado: CLO-Phoenix/android_device_xiaomi_sm6150-common, rama bery, BoardConfigCommon.mk define AB_OTA_UPDATER := false y sm6150.mk añade bootable/deprecated-ota a PRODUCT_SOONG_NAMESPACES. La rama vauxite también declara esa dependencia y contiene overlay AOSPA. custom-ship/android_device_RM6785, commit 73db0022d630a04899661eff8fb448172353a1dd, también declara AB_OTA_UPDATER := false y el namespace deprecated-ota con sección AOSPA. Estos son ejemplos de fuente, no prueba de un build Calcite instalado con éxito. No se encontró un ejemplo Xiaomi no A/B Calcite que produzca una OTA con el pipeline habitual sin update-binary. No presentar falta de resultados como imposibilidad universal.

Diferencia de objetivos: m droid/droidcore compila imágenes; otapackage produce la OTA. Evitar otapackage no demuestra que se haya resuelto instalación/actualización. En el rom-build.sh actual, la ruta de imagen fastboot también invoca m otatools target-files-package; target-files exige updater si AB_OTA_UPDATER=false. Por tanto cambiar sólo al modo imgzip del script no evita este error en nuestra configuración. No se lanzó otro build durante esta investigación.

## Dependencia updater autorizada e incorporada

El usuario aceptó usar el componente publicado si no requiere parchear proyectos externos. Se incorporó AOSPA/android_bootable_deprecated-ota como dependencia en sólo lectura, sin modificar sus fuentes. AGENTS.md permite ese checkout y exclusivamente .repo/local_manifests/zz-umi-deprecated-ota.xml; backup /tmp/umi_deprecated_ota_AGENTS.before.md. XML canónico propio docs/zz-umi-deprecated-ota.xml copiado al override. Manifest efectivo /tmp/umi_deprecated_ota_effective_manifest.xml confirma un único proyecto, SHA 951a7b93163bf46c424554a82dfb222b76d2e652, upstream vauxite.

Importación directa git clone --branch vauxite --single-branch y switch --detach al SHA, sin repo sync, reset, limpieza ni cambios a fuentes. Checkout limpio, HEAD correcto. Log /tmp/umi_deprecated_ota_import.log. Validación dirigida en curso: source build/envsetup.sh; lunch aospa_umi-userdebug; m updater -j8. Log /tmp/umi_updater_validation.log; código final en /tmp/umi_updater_validation.result cuando termine. Si pasa, reanudar m otapackage -j8; la compilación completa ya está autorizada.

### Validación updater: incompatibilidad Vauxite y revisión pública Android17

La prueba AOSPA Vauxite terminó RC1 a los 45 segundos durante Soong: non_ab_unit_tests depende simultáneamente de android.hardware.health-V3-ndk-source y V5, esta última mediante libhealthshim del recovery actual. Log /tmp/umi_updater_validation.log. Ninguna fuente externa fue parcheada.

Se encontró corrección pública exacta en LineageOS/android_bootable_deprecated-ota, rama lineage-24.0 (Android17): commit 8a3e0a90ed77435f391187ab4b1411f2cb37fa6c, deprecated_tests: use health AIDL HAL V5. Se seleccionó la revisión completa publicada a60893a68b92701ff76b366c44910915c5f1fed4, conservando la dependencia en sólo lectura, dentro de la autorización del usuario para implementar updater sin parches externos.

Se añadió remoto lineage, se hizo fetch de su rama y switch detached al SHA, sin reset/clean ni ediciones de código. XML canónico docs/zz-umi-deprecated-ota.xml y copia instalada ahora declaran LineageOS/android_bootable_deprecated-ota, ese SHA y upstream lineage-24.0. AGENTS.md admite revisiones publicadas AOSPA o LineageOS compatibles como dependencia de sólo lectura; no añade un repo writable. Backups XML AOSPA /tmp/umi_0_deprecated_ota_AOSPA.xml y /tmp/umi_1_deprecated_ota_AOSPA.xml. Import log /tmp/umi_updater_lineage_import.log. Manifest efectivo /tmp/umi_updater_lineage_effective_manifest.xml.

Nueva prueba dirigida m updater -j8 en curso: /tmp/umi_updater_lineage_validation.log; resultado /tmp/umi_updater_lineage_validation.result. Aún pendiente. Reanudar otapackage sólo cuando pase; autorización completa ya existe.

### Resultado LineageOS y propuesta AOSP Android 17 pendiente de autorización

La prueba LineageOS terminó RC1 tras 4:38: bootable/deprecated-ota/updater/install.cpp:68:10, fatal error: otautil/ziputil.h file not found. El conflicto Health V3/V5 quedó superado. Log /tmp/umi_updater_lineage_validation.log; resultado /tmp/umi_updater_lineage_validation.result = 1. No hay una compilación activa ni se reanudó otapackage.

Evidencia: LineageOS añade package_extract_dir y ExtractPackageRecursive a updater/install.cpp y depende de ziputil, restaurado en su recovery por f05bdde7bfe852fee17d8487cc87ff58f979cfec. El recovery de AOSPA Calcite no contiene esa cabecera; no se parcheó. La implementación AOSPA Vauxite no depende de ella.

Se encontró AOSP android17-release, revisión d9145a6f8e393e5925d43c402da98da5dd6dff76 en aosp-mirror-neo/platform_bootable_deprecated-ota. tests/Android.bp usa Health V5 (commit público Google 8a3e0a90ed77435f391187ab4b1411f2cb37fa6c) y updater/install.cpp no incluye ziputil ni ExtractPackageRecursive. Comparación publicada con la base AOSPA 951a7b93163bf46c424554a82dfb222b76d2e652: sólo tres archivos difieren, edify/include/edify/updater_interface.h, tests/Android.bp y updater/Android.bp; install.cpp permanece idéntico. Fuentes: https://github.com/aosp-mirror-neo/platform_bootable_deprecated-ota/tree/d9145a6f8e393e5925d43c402da98da5dd6dff76 y https://github.com/aosp-mirror-neo/platform_bootable_deprecated-ota/compare/951a7b93163bf46c424554a82dfb222b76d2e652...d9145a6f8e393e5925d43c402da98da5dd6dff76 . Compatibilidad de compilación aún no verificada.

Propuesta concreta: dependencia AOSP intacta de sólo lectura, sin octavo fork ni parche externo. Manifest preparado en /tmp/umi-updater-aosp-proposed-manifest.xml, todavía NO instalado. La revisión automática rechazó remote add/fetch/switch porque la excepción actual sólo permite AOSPA o LineageOS. La importación no se ejecutó; checkout limpio sigue en a60893a68b92701ff76b366c44910915c5f1fed4. Se pidió al usuario ampliar la excepción a AOSP. Esperar esa autorización antes de cambiar checkout, AGENTS o manifests. Tras autorización, fijar SHA, validar manifest efectivo y ejecutar m updater -j8 con lunch aospa_umi-userdebug; sólo si pasa, reanudar la compilación completa ya autorizada.

### Dependencia AOSP autorizada e importada

El usuario respondió expresamente: «Sí, autorizar la dependencia AOSP». Se amplió únicamente la excepción de dependencia de sólo lectura en AGENTS.md, sin autorizar parches en bootable. Se instalaron el XML canónico y su copia local con aosp-mirror-neo/platform_bootable_deprecated-ota, upstream android17-release y SHA d9145a6f8e393e5925d43c402da98da5dd6dff76. Backups LineageOS: /tmp/umi-updater-lineage-manifest-backup-0.xml y -1.xml.

Importación RC0 mediante remoto aosp, fetch android17-release y switch detached al SHA; checkout limpio, sin parches ni repo sync. Log /tmp/umi_updater_aosp_import.log. Manifest efectivo /tmp/umi_updater_aosp_effective_manifest.xml validado: un solo proyecto, SHA correcto y copias XML idénticas. git diff --check del common pasa.

Prueba dirigida iniciada: source build/envsetup.sh; lunch aospa_umi-userdebug; m updater -j8. Log /tmp/umi_updater_aosp_validation.log; resultado final /tmp/umi_updater_aosp_validation.result. Pendiente. Si pasa, reanudar m otapackage -j8, ya autorizado.

Resultado: updater AOSP compiló RC0 en 48 segundos, incluido enlace estático e instalación de out/target/product/umi/obj/EXECUTABLES/updater_intermediates/updater y system/bin/updater. Los dos fallos anteriores quedan superados sin parches en repos externos. No implica todavía que otapackage ni la ROM completa hayan pasado.

Se reanuda la compilación completa autorizada con lunch aospa_umi-userdebug y m otapackage -j8, sin sync ni clean. Log nuevo /tmp/umi_full_rom_build_aosp_updater.log; código final /tmp/umi_full_rom_build_aosp_updater.result. Compilación en curso; mantener este registro actualizado con el resultado y siguiente bloqueo si aparece.

### Relevo por límite de uso: estado comprobado 2026-10-02

Nueva captura del usuario: 5 % restante del límite de 5 horas; la interfaz indica restablecimiento a las 18:22. Es una lectura de la captura, no un saldo consultado automáticamente. Codex no dispone de un contador en vivo del uso ni de créditos de la cuenta.

Último estado comprobado: compilación activa, progreso 9 % (1515/15474 tareas), ningún marcador FAILED: en el log, resultado final pendiente. PID m 2838925; soong_ui 2839008; ninja 2866367. El comando solicitado es m otapackage -j8; observación de ps: el ninja generado aparece con -j 500 y -l 550, por lo que no debe afirmarse que el proceso efectivo está limitado a ocho trabajos sin revisar la configuración. No se modificó esa configuración ni se interrumpió la compilación. Los porcentajes y la estimación de tiempo son provisionales y pueden variar.

Antes de continuar desde otro chat, comprobar el proceso y el resultado en el mismo servidor. NO iniciar otra compilación si esta sigue activa. Comandos de sólo lectura, salida acotada y sin terminar la sesión:

```bash
tail -n 15 /tmp/umi_full_rom_build_aosp_updater.log
if test -f /tmp/umi_full_rom_build_aosp_updater.result; then cat /tmp/umi_full_rom_build_aosp_updater.result; else printf 'Resultado todavía pendiente\n'; fi
ps -p 2838925,2839008,2866367 -o pid,etime,comm
```

Si RC0, identificar y verificar los ZIP/imágenes generados en out/target/product/umi; la compilación correcta no demuestra funcionamiento en el teléfono. No flashear ni publicar sin la autorización pertinente. Si RC distinto de cero, identificar el primer FAILED: y su error en el log, investigar implementación pública y mantener las restricciones de propiedad antes de proponer el cambio mínimo. No normalizar branches, no repo sync ni clean, y no repetir las pruebas dirigidas que ya pasaron salvo que un cambio lo justifique.

Este documento y los XML canónicos de device/xiaomi/sm8250-common/docs son cambios locales sin commit/push. Los forks de audio e interfaces sí están publicados y sus revisiones están fijadas como se documentó arriba. Los archivos de /tmp son propios de este servidor y no se deben considerar una copia duradera para migrar. Para ChatGPT normal, adjuntar este archivo Markdown o pegar su contenido: ese chat no puede leer directamente esta ruta local ni los logs del servidor sin que el usuario se los proporcione.
