set -euo pipefail
cd "$GITHUB_WORKSPACE/site"
cp ../next.wasm play/public/atto_compiler.wasm
git grep -lE '3cf6f4c654b5454f21f49b5d765389b64bfd68d9bf112850cc6b79ea9877e4bd|6b1c6785a51022f503fc06229301f8cf3f2b0e90|ca5b97eef593bbe82671312254cdfdc51672adfc|3737233' -- play .github comparisons | grep -v release-candidates | xargs sed -i -e 's/3cf6f4c654b5454f21f49b5d765389b64bfd68d9bf112850cc6b79ea9877e4bd/fad66d6cd84232cf85d98d488a299c2075ad8858c9e549425f4cd4ed7d599218/g' -e 's/6b1c6785a51022f503fc06229301f8cf3f2b0e90/154e8d34507f44560a64294e1c8909f4e72bc536/g' -e 's/ca5b97eef593bbe82671312254cdfdc51672adfc/ef0699d3988613775c3d67f00a605f6c745a9d84/g' -e 's/3737233/3871031/g'
git status --short
