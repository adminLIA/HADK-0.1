#!/bin/sh
# IAg Development Kit: double click to start the editor (macOS).
# The first time, macOS may ask to confirm it: right click > Open.
exec "$(cd "$(dirname "$0")" && pwd)/scripts/run-editor" "$@"
