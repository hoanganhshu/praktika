cmake_minimum_required(VERSION 3.22.1)
project(leo_frame_processor)

add_library(leo_frame_processor SHARED leo_frame_processor.cpp)
find_library(log-lib log)
find_library(jnigraphics-lib jnigraphics)
target_link_libraries(leo_frame_processor ${log-lib} ${jnigraphics-lib})
