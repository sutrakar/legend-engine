# REPL Container Development

This repo can be developed from the command line without installing Java or Maven on the host. The workflow below uses Podman and works well on Fedora-based systems such as Bazzite.

## What This Setup Does

- uses a prebuilt Maven + JDK 11 image
- mounts the repo into the container
- keeps the Maven cache under `.cache/home/.m2` in the repo
- gives a stable wrapper command for common REPL tasks

`build-repl-client` intentionally uses `mvn clean package -DskipTests` instead of `compile`. Parts of the REPL dependency graph consume sibling `tests` classifier artifacts, so a plain compile is not enough, and a clean build avoids a stale-state PAR generation failure in the current repo checkout.

The current repo also needs a larger Maven heap for the full clean REPL-client path. The wrapper defaults to `-Xmx8g`, and you can override that with `LEGEND_ENGINE_DEV_MAVEN_OPTS` if you need to tune it.

## Prerequisites

- `podman`

No host Java or Maven installation is required.

## Quick Start

From the repo root:

```sh
./tools/repl-dev doctor
./tools/repl-dev pull-image
./tools/repl-dev smoke-protocol
./tools/repl-dev build-repl-client
./tools/repl-dev run-repl-client
./tools/repl-dev launch-repl-client
./tools/repl-dev shell
```

If you are starting from a fresh clone and want the shortest path to a working interactive REPL, see [repl-fresh-clone.md](./repl-fresh-clone.md).
If you only need a successful build from fresh-clone `master`, and do not need the later runtime patch yet, see [repl-build-from-fresh-clone.md](./repl-build-from-fresh-clone.md).

## Common Commands

```sh
./tools/repl-dev pull-image
./tools/repl-dev doctor
./tools/repl-dev smoke-protocol
./tools/repl-dev build-repl-client
./tools/repl-dev run-repl-client
./tools/repl-dev launch-repl-client
./tools/repl-dev pmcd-compile --pmcd path/to/model.pmcd.json --pretty
./tools/repl-dev launch-pmcd-compile --pmcd path/to/model.pmcd.json --pretty
./tools/repl-dev package-repl-client
./tools/repl-dev package-repl-assembly
```

## PMCD Compile CLI

The REPL client now includes a non-interactive PMCD compile entry point:

```sh
./tools/repl-dev pmcd-compile --pmcd path/to/model.pmcd.json --pretty
cat path/to/model.pmcd.json | ./tools/repl-dev pmcd-compile --pmcd -
```

The command emits JSON with separate `errors` and `warnings` arrays and exits:

- `0` when compilation succeeds without errors
- `1` when PMCD compilation reports one or more errors
- `2` for CLI usage, file IO, or PMCD deserialization failures

Once you have already run a bootstrap command that installs the REPL client dependencies locally, use the fast path:

```sh
./tools/repl-dev launch-pmcd-compile --pmcd path/to/model.pmcd.json --pretty
```

## Launching The REPL Client

To validate the interactive REPL loop from the command line:

```sh
./tools/repl-dev run-repl-client
```

Type `exit` or press `Ctrl+D` to quit.

After the bootstrap install has completed once, use the fast path for repeated launches:

```sh
./tools/repl-dev launch-repl-client
```

## Dev Container

The repo now includes `.devcontainer/devcontainer.json`.

The configuration is intended for editors that support the Dev Containers specification, while `./tools/repl-dev` is the command-line entry point for day-to-day use and validation.

## Notes

- The Maven cache is stored in `.cache/home/.m2` and is ignored by Git.
- The wrapper forces Maven local-repository writes into the mounted cache path so artifacts installed in one container invocation are visible to later invocations.
- The default base image is `docker.io/library/maven:3.9.9-eclipse-temurin-11`. Override it with `LEGEND_ENGINE_DEV_BASE_IMAGE`.
- The wrapper defaults to `MAVEN_OPTS=-Xmx8g`. Override it with `LEGEND_ENGINE_DEV_MAVEN_OPTS` when you need a smaller or larger heap.
- The wrapper defaults to `-Dmaven.repo.local=/tmp/legend-engine-cache/home/.m2/repository`. Override it with `LEGEND_ENGINE_DEV_MAVEN_REPO_LOCAL` only if you need to redirect the local Maven repository deliberately.
- The wrapper disables SELinux labeling for the container because that is required on this Bazzite host for the base image to execute correctly under rootless Podman.
- `smoke-protocol` is the fast environment sanity check. `build-repl-client` is the reliable REPL path because it runs a clean build and avoids the stale-state `core_functions_unclassified` PAR-generation conflict.
- `run-repl-client` uses a clean REPL client install build, then launches the interactive REPL through the app-assembly classpath model that the repo's own `repl.sh` uses. This avoids a runtime initialization defect seen with Maven `exec:java` for the interactive client on this checkout.
- `pmcd-compile` still uses a second module-scoped Maven invocation after the clean install, so the freshly built snapshots must be present in the local Maven repository.
- `launch-repl-client` packages the filtered app-assembly files and then starts the REPL with plain `java -cp`; `launch-pmcd-compile` is the cheap follow-on command for the non-interactive PMCD CLI.
