set -euo pipefail
cd "$GITHUB_WORKSPACE/site"
old() { node -p "require('./play/public/atto_compiler.receipt.json').$1"; }
SHA=$(old compiler_sha256) HEAD_=$(old source_head) TREE=$(old source_tree) BYTES=$(old compiler_bytes)
echo "replacing $SHA ($BYTES) from $HEAD_ $TREE"
cp ../next.wasm play/public/atto_compiler.wasm
git grep -lE "$SHA|$HEAD_|$TREE|$BYTES" -- play .github comparisons | grep -v release-candidates | xargs sed -i -e "s/$SHA/fad66d6cd84232cf85d98d488a299c2075ad8858c9e549425f4cd4ed7d599218/g" -e "s/$HEAD_/154e8d34507f44560a64294e1c8909f4e72bc536/g" -e "s/$TREE/ef0699d3988613775c3d67f00a605f6c745a9d84/g" -e "s/$BYTES/3871031/g"
test "$(old compiler_sha256)" = fad66d6cd84232cf85d98d488a299c2075ad8858c9e549425f4cd4ed7d599218
git status --short
