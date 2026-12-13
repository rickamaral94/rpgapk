cmake_minimum_required(VERSION 3.22)
project(rpgllama C CXX)

# Biblioteca JNI que expõe o llama.cpp ao jogo.
# Usada tanto pelo app Android (via externalNativeBuild) quanto pelo teste de host (tools/build-host-llama.sh).

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_POSITION_INDEPENDENT_CODE ON)
set(LLAMA_BUILD_COMMON OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_TESTS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_TOOLS OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_EXAMPLES OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_SERVER OFF CACHE BOOL "" FORCE)
set(LLAMA_BUILD_APP OFF CACHE BOOL "" FORCE)
set(LLAMA_CURL OFF CACHE BOOL "" FORCE)
set(BUILD_SHARED_LIBS OFF CACHE BOOL "" FORCE)
set(GGML_OPENMP OFF CACHE BOOL "" FORCE)
set(GGML_LLAMAFILE ON CACHE BOOL "" FORCE)
if (ANDROID)
    # Binário portátil: sem otimizações específicas da CPU do computador que compila.
    set(GGML_NATIVE OFF CACHE BOOL "" FORCE)
    if (ANDROID_ABI STREQUAL "arm64-v8a")
        set(GGML_CPU_ARM_ARCH "armv8.2-a+dotprod" CACHE STRING "" FORCE)
    endif()
endif()

add_subdirectory(${CMAKE_CURRENT_SOURCE_DIR}/../third_party/llama.cpp ${CMAKE_CURRENT_BINARY_DIR}/llama.cpp)

add_library(rpgllama SHARED rpg_llama_jni.cpp)
target_compile_options(rpgllama PRIVATE -Wno-deprecated-declarations)

if (ANDROID)
    find_library(log-lib log)
    target_link_libraries(rpgllama PRIVATE llama ggml ${log-lib})
    target_link_options(rpgllama PRIVATE "-Wl,-z,max-page-size=16384")
else()
    find_package(JNI REQUIRED)
    target_include_directories(rpgllama PRIVATE ${JNI_INCLUDE_DIRS})
    target_link_libraries(rpgllama PRIVATE llama ggml)
endif()
