set -euo pipefail
cd "$GITHUB_WORKSPACE"
test "$(git -C rs rev-parse HEAD^{tree})" = ef0699d3988613775c3d67f00a605f6c745a9d84
rustup toolchain install 1.85.1 --profile minimal --target wasm32-unknown-unknown
(cd rs; cargo +1.85.1 fetch --locked; CARGO_PROFILE_RELEASE_OPT_LEVEL=z cargo +1.85.1 rustc --locked --offline --release --lib --target wasm32-unknown-unknown -- -C link-arg=--max-memory=67108864)
npm ci --prefix site/.github/wasm-opt --ignore-scripts
node --stack-size=8000 site/.github/wasm-opt/node_modules/binaryen/bin/wasm-opt -Oz --enable-bulk-memory --enable-sign-ext --enable-mutable-globals --enable-nontrapping-float-to-int --enable-reference-types --enable-multivalue rs/target/wasm32-unknown-unknown/release/atto_compiler.wasm -o next.wasm
rm -rf site/.github/wasm-opt/node_modules
SUM=$(shasum -a 256 next.wasm | cut -d' ' -f1); echo "::notice::$(uname -s) $(wc -c < next.wasm) $SUM"
test "$SUM" = fad66d6cd84232cf85d98d488a299c2075ad8858c9e549425f4cd4ed7d599218
cp site/play/public/atto_compiler.wasm old.wasm
