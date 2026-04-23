# Build REPL From Fresh Clone

This guide is intentionally limited to one goal:

- start from a fresh clone
- do not assume any local Java or Maven installation
- build the REPL artifacts successfully from the command line

It does **not** assume the later interactive-launch patch is present.
It does **not** assume the PMCD CLI work is present.

If another agent follows this document exactly, it should be able to get to a successful REPL build on plain `master`.

## Scope

This guide covers:

- the minimum environment assumptions
- the exact commands to run
- the known failure modes to avoid
- the expected output/artifacts after success

This guide does **not** cover:

- running the interactive REPL successfully after build
- any PMCD/AST/compile CLI feature work
- any host-level Java or Maven installation

## Starting Point

Assume a fresh clone of the outer repo and that the actual Maven repo you want to build is:

```sh
code/legend-engine
```

From the outer repo root:

```sh
cd code/legend-engine
git checkout master
git pull --ff-only
```

If you are already on a clean fresh clone, the `git` commands above should be cheap and uneventful.

## Required Host Prerequisite

You need:

- `podman`

You do **not** need:

- host Java
- host Maven

## Why The Build Must Be Done This Way

There are a few repo-specific constraints that matter:

1. The repo expects Java 11.
2. The REPL client path is large and expensive. A clean build can take about `20 minutes`.
3. A plain `compile` is not enough for the REPL client path. Use `clean package`.
4. On this checkout, a smaller Maven heap can OOM in the middle of the reactor. Use `MAVEN_OPTS=-Xmx8g`.
5. The `package-repl-assembly` helper on plain `master` is not reliable. Use the explicit Maven command shown below instead.

## Recommended Command Sequence

Run these commands in order from:

```sh
code/legend-engine
```

### 1. Verify the container toolchain

```sh
./tools/repl-dev doctor
```

What this should prove:

- Podman can start the Maven image
- Java is available inside the container
- Maven is available inside the container

### 2. Pull the base image explicitly

```sh
./tools/repl-dev pull-image
```

This is optional if `doctor` already pulled it, but explicit is better on a fresh clone.

### 3. Run a cheap sanity build first

```sh
MAVEN_OPTS=-Xmx8g ./tools/repl-dev smoke-protocol
```

Why:

- this is much cheaper than the full REPL path
- it proves the containerized Maven workflow is working before you spend `20 minutes` on the big build

### 4. Build the REPL client and all required upstream modules

```sh
MAVEN_OPTS=-Xmx8g ./tools/repl-dev build-repl-client
```

This is the primary build command for the REPL path on plain `master`.

What it does:

- runs a clean Maven build
- targets `legend-engine-repl-client`
- uses `-am` to build required upstream modules
- skips tests

Why this command matters:

- it avoids the stale-state problems seen on non-clean runs
- it goes through the reactor path that the REPL client actually needs

### 5. Build the REPL app assembly explicitly

Do **not** use:

```sh
./tools/repl-dev package-repl-assembly
```

on plain `master`.

Instead, run:

```sh
MAVEN_OPTS=-Xmx8g ./tools/repl-dev mvn \
  -pl legend-engine-config/legend-engine-repl/legend-engine-repl-app-assembly \
  -am \
  -DskipTests \
  package
```

Why:

- on plain `master`, the wrapper subcommand points at the filtered `assemble` path instead of the actual reactor module
- the explicit command above targets the real Maven module and works

## Success Criteria

If the build succeeds, you should have:

### REPL client build output

Under:

[legend-engine-repl-client/target](/var/home/jhaabhi/kritlok/github/legend/code/legend-engine/legend-engine-config/legend-engine-repl/legend-engine-repl-client/target)

Typical useful files include the built jar and other Maven outputs for the client module.

### REPL app assembly output

Under:

[legend-engine-repl-app-assembly/target/repl-app/repl-app](/var/home/jhaabhi/kritlok/github/legend/code/legend-engine/legend-engine-config/legend-engine-repl/legend-engine-repl-app-assembly/target/repl-app/repl-app)

That directory should contain at least:

- filtered `pom.xml`
- `repl.sh`
- `repl.bat`

## Expected Cost

On the current machine and repo state:

- `smoke-protocol`: short sanity check
- `build-repl-client`: about `19-20 minutes`
- memory pressure is significant enough that `-Xmx8g` is the safe default for this path

This is a heavy build. Slow does not necessarily mean broken.

## Known Gotchas

### 1. Do not use plain `compile`

Do not replace the REPL client build with a simple compile command.

Use:

```sh
clean package
```

Why:

- parts of the graph need outputs that are not satisfied by a compile-only pass

### 2. Do not lower heap casually

If you omit the `MAVEN_OPTS=-Xmx8g` override, you risk a late reactor OOM.

### 3. Do not trust `package-repl-assembly` on plain `master`

Use the explicit Maven command from this guide instead.

### 4. Do not confuse “build succeeds” with “interactive REPL launch is fixed”

This guide is only about getting to a successful build.

Later runtime work may still be needed if your next goal is:

- start the interactive REPL cleanly
- add new CLI entrypoints
- iterate on REPL runtime behavior

## One-Shot Copy/Paste Sequence

If another agent wants the shortest reproducible path, use this exact block:

```sh
cd code/legend-engine
git checkout master
git pull --ff-only

./tools/repl-dev doctor
./tools/repl-dev pull-image

MAVEN_OPTS=-Xmx8g ./tools/repl-dev smoke-protocol
MAVEN_OPTS=-Xmx8g ./tools/repl-dev build-repl-client

MAVEN_OPTS=-Xmx8g ./tools/repl-dev mvn \
  -pl legend-engine-config/legend-engine-repl/legend-engine-repl-app-assembly \
  -am \
  -DskipTests \
  package
```

If all three containerized Maven commands succeed, the fresh-clone REPL build objective is satisfied.

If you want the same outcome without Podman and with a host-installed JDK/Maven toolchain, see [repl-build-direct-maven-from-fresh-clone.md](./repl-build-direct-maven-from-fresh-clone.md).
