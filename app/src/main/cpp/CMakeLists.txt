cmake_minimum_required(VERSION 3.22)
project(mishkax)

# 体积优化
set(MISHKAX_C_OPTS -Os -fvisibility=hidden -ffunction-sections -fdata-sections)
set(MISHKAX_LINK_OPTS -Wl,--gc-sections -Wl,--strip-all -Wl,--exclude-libs,ALL)

# libmishkax.so：fork+exec 与子进程判活的 JNI 实现（Android ProcessBuilder 会关掉 TUN fd）
add_library(mishkax SHARED process_helper.c)
target_link_libraries(mishkax PRIVATE log)
target_compile_options(mishkax PRIVATE ${MISHKAX_C_OPTS})
target_link_options(mishkax PRIVATE ${MISHKAX_LINK_OPTS})

# libmihomo.so（IMPORTED）：cgo c-shared
set(MIHOMO_CORE_DIR "${CMAKE_SOURCE_DIR}/../jniLibs/${ANDROID_ABI}")
add_library(mihomo_imported SHARED IMPORTED)
set_target_properties(mihomo_imported PROPERTIES
        IMPORTED_LOCATION "${MIHOMO_CORE_DIR}/libmihomo.so"
        IMPORTED_SONAME "libmihomo.so")

# libmishkax_jni.so：薄 JNI 桥
add_library(mishkax_jni SHARED mishkax_jni.c)
target_include_directories(mishkax_jni PRIVATE "${MIHOMO_CORE_DIR}")
target_link_libraries(mishkax_jni PRIVATE log mihomo_imported)
target_compile_options(mishkax_jni PRIVATE ${MISHKAX_C_OPTS})
target_link_options(mishkax_jni PRIVATE ${MISHKAX_LINK_OPTS})

# libmihomo_runner.so：薄 PIE 可执行 wrapper
add_executable(mihomo_runner mihomo_wrapper.c)
target_link_libraries(mihomo_runner PRIVATE log dl)
set_target_properties(mihomo_runner PROPERTIES
        OUTPUT_NAME "mihomo_runner"
        PREFIX "lib"
        SUFFIX ".so")
target_compile_options(mihomo_runner PRIVATE ${MISHKAX_C_OPTS} -fPIE)
target_link_options(mihomo_runner PRIVATE ${MISHKAX_LINK_OPTS} -pie -Wl,-z,now -Wl,-z,relro)
