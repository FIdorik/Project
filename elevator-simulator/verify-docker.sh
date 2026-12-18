#!/bin/sh
set -eu
cd "$(dirname "$0")"
export MSYS_NO_PATHCONV=1
case "$(uname -s)" in
  MINGW*|MSYS*|CYGWIN*) mount_dir="$(pwd -W)/examples" ;;
  *) mount_dir="$PWD/examples" ;;
esac
mkdir -p evidence
rm -f evidence/docker-verification.json
docker version > evidence/docker-version.txt 2>&1
docker build --progress=plain -t elevator-demo . > evidence/docker-build.txt 2>&1
docker run --rm elevator-demo > evidence/docker-demo.txt 2>&1
grep -F 'Completed: 3 | ticks: 8 | average wait: 3.00' evidence/docker-demo.txt
docker run --rm --mount "type=bind,source=$mount_dir,target=/data,readonly" elevator-demo /data/scenario.json > evidence/docker-custom.txt 2>&1
grep -F 'Completed: 2 | ticks: 6 | average wait: 2.00' evidence/docker-custom.txt
docker run --rm elevator-demo --help > evidence/docker-help.txt
set +e
docker run --rm elevator-demo /missing.json > evidence/docker-invalid.txt 2>&1
status=$?
set -e
test "$status" -eq 2
docker build --target tests -t elevator-tests . > evidence/docker-test-build.txt 2>&1
docker run --rm elevator-tests > evidence/docker-tests.txt 2>&1
grep -F 'Tests run: 169, Failures: 0, Errors: 0, Skipped: 0' evidence/docker-tests.txt
grep -F 'Tests run: 7, Failures: 0, Errors: 0, Skipped: 0' evidence/docker-tests.txt
grep -F 'BUILD SUCCESS' evidence/docker-tests.txt
docker run --rm --entrypoint sh elevator-demo -c \
  'test ! -d /workspace && test ! -d /root/.m2 && ! command -v mvn && ! command -v javac'
printf '%s\n' '{"verified":true,"unitTests":169,"integrationTests":7}' > evidence/docker-verification.json
printf '%s\n' 'Docker verification passed.'
