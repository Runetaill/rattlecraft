#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
commit=3237c1496bb7566637d2bacf51c67d8c984d4e56
if [ ! -e rattle ]; then
  git clone https://github.com/anthropics/rattle.git rattle
  git -C rattle checkout "$commit"
fi
cd rattle/antt
cargo build --release -p antt -p antt-core
