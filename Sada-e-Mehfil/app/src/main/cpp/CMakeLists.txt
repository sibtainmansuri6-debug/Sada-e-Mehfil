cmake_minimum_required(VERSION 3.22.1)
project(sada_audio)

add_library(sada_audio SHARED audio_engine.cpp)
find_package(oboe REQUIRED CONFIG)
find_library(log-lib log)

target_compile_features(sada_audio PRIVATE cxx_std_17)
target_link_libraries(sada_audio PRIVATE oboe::oboe ${log-lib})
