#!/usr/bin/env bash
# Xvfb needs a software GLX provider when it starts. Install both backends before
# opening the display so modern SDL and older GLFW clients can use the same job.
set -euo pipefail
sudo apt-get -o Acquire::Retries=3 update -qq
sudo apt-get -o Acquire::Retries=3 install -y --no-install-recommends \
  xvfb xauth libgl1-mesa-dri libglx-mesa0 libegl-mesa0 mesa-utils mesa-vulkan-drivers
export LIBGL_ALWAYS_SOFTWARE=1
export GALLIUM_DRIVER=llvmpipe
export ALSOFT_DRIVERS=null
mkdir -p build/ci-reports
exec xvfb-run -a -s '-screen 0 1280x1024x24 +extension GLX -noreset' \
  bash -euo pipefail -c '
    glxinfo -B | tee build/ci-reports/renderer.txt
    grep -iq "OpenGL renderer string: .*llvmpipe" build/ci-reports/renderer.txt
    exec "$@"
  ' siu-display "$@"
