# Build REPL From Fresh Clone With Local Maven

This guide is for the case where you want to build the REPL directly on the host with a local JDK and local Maven.

It intentionally does **not** use:

- `podman`
- `.devcontainer`
- `./tools/repl-dev`

It is written for a fresh clone and is scoped only to getting the REPL artifacts to build successfully.

## Scope

This guide covers:

- required Java and Maven versions
- exact verification commands
- exact Maven commands to build the REPL artifacts
- known build gotchas

This guide does **not** cover:

- interactive REPL launch fixes
- PMCD CLI or other later feature work
- containerized workflows

## Starting Point

Assume the repo has just been cloned and you are building the actual Maven repo at:

```sh
code/legend-engine
```

From the outer repo root:

```sh
cd code/legend-engine
git checkout master
git pull --ff-only
```

## Required Tool Versions

The top-level Maven build declares these constraints in [pom.xml](/var/home/jhaabhi/kritlok/github/legend/code/legend-engine/pom.xml):

- Java: `[11.0.10,12)`
- Maven: `>= 3.6.2`

In practice:

- use a JDK `11.x`
- do **not** use Java `8`
- do **not** use Java `17` or newer for this build path
- use Maven `3.6.2` or newer

## Verify Local Toolchain

Run:

```sh
java -version
mvn -version
```

What you want to see:

- Java version is `11.x`
- Maven version is at least `3.6.2`
- Maven is using that same Java 11 runtime

If `mvn -version` shows a different Java than `java -version`, fix `JAVA_HOME` before continuing.

Example shape:

```sh
export JAVA_HOME=/path/to/jdk-11
export PATH="$JAVA_HOME/bin:$PATH"
```

Then rerun:

```sh
java -version
mvn -version
```

## Why This Build Needs Extra Care

There are a few repo-specific constraints that matter:

1. The REPL client path is large and expensive.
2. A clean REPL-client-targeted build still pulls a large upstream reactor.
3. `compile` is not enough for the REPL client path. Use `clean package`.
4. On this checkout, the safe heap setting for the clean REPL build is `-Xmx8g`.
5. Non-clean retries can hit stale generated state, so the reliable path is the clean build shown below.

## Recommended Fresh-Clone Build Sequence

Run all commands from:

```sh
code/legend-engine
```

### 1. Optional cheap sanity check

This step is not mandatory, but it is a good fast signal that the local toolchain is wired correctly before you spend `20 minutes` on the large build.

```sh
MAVEN_OPTS=-Xmx8g mvn -ntp \
  -pl legend-engine-core/legend-engine-core-base/legend-engine-core-language-pure/legend-engine-protocol \
  -am \
  -DskipTests \
  compile
```

### 2. Build the REPL client path

This is the main build command:

```sh
MAVEN_OPTS=-Xmx8g mvn -ntp \
  -pl legend-engine-config/legend-engine-repl/legend-engine-repl-client \
  -am \
  -DskipTests \
  clean \
  package
```

Why this exact command:

- `-pl ...repl-client` targets the REPL client module
- `-am` brings in required upstream modules
- `-DskipTests` keeps the build focused on artifact production
- `clean package` is the reliable path on this repo

### 3. Build the REPL app assembly

After the client path succeeds, build the REPL assembly explicitly:

```sh
MAVEN_OPTS=-Xmx8g mvn -ntp \
  -pl legend-engine-config/legend-engine-repl/legend-engine-repl-app-assembly \
  -am \
  -DskipTests \
  package
```

Why this matters:

- it produces the filtered REPL app assembly files
- it gives you the build artifacts that the later runtime/launch work will consume

## Success Criteria

If the build succeeds, you should have:

### REPL client outputs

Under:

[legend-engine-repl-client/target](/var/home/jhaabhi/kritlok/github/legend/code/legend-engine/legend-engine-config/legend-engine-repl/legend-engine-repl-client/target)

### REPL assembly outputs

Under:

[legend-engine-repl-app-assembly/target/repl-app/repl-app](/var/home/jhaabhi/kritlok/github/legend/code/legend-engine/legend-engine-config/legend-engine-repl/legend-engine-repl-app-assembly/target/repl-app/repl-app)

That directory should contain at least:

- `pom.xml`
- `repl.sh`
- `repl.bat`

## Expected Build Cost

On the current repo state and machine class we observed:

- the REPL client build path is heavy
- the clean REPL build can take about `19-20 minutes`
- memory pressure is high enough that `MAVEN_OPTS=-Xmx8g` is the safe default

Slow is expected here.

## Known Gotchas

### 1. Wrong Java version

If Java is not in `[11.0.10,12)`, the build can fail early due to Maven enforcer rules.

### 2. Maven using the wrong Java

`java -version` and `mvn -version` can disagree. Always trust `mvn -version` for what the build will really use.

### 3. Using `compile` instead of `clean package`

Do not replace the REPL build with a plain compile. The reliable command here is:

```sh
clean package
```

### 4. Using too little heap

If you omit `MAVEN_OPTS=-Xmx8g`, you risk a late reactor OOM.

### 5. Retrying without `clean`

If a previous attempt failed partway through, rerun the documented `clean package` command rather than trying to resume with a lighter incremental build.

## One-Shot Copy/Paste Sequence

If another agent wants a single reproducible sequence, use this exact block:

```sh
cd code/legend-engine
git checkout master
git pull --ff-only

java -version
mvn -version

MAVEN_OPTS=-Xmx8g mvn -ntp \
  -pl legend-engine-core/legend-engine-core-base/legend-engine-core-language-pure/legend-engine-protocol \
  -am \
  -DskipTests \
  compile

MAVEN_OPTS=-Xmx8g mvn -ntp \
  -pl legend-engine-config/legend-engine-repl/legend-engine-repl-client \
  -am \
  -DskipTests \
  clean \
  package

MAVEN_OPTS=-Xmx8g mvn -ntp \
  -pl legend-engine-config/legend-engine-repl/legend-engine-repl-app-assembly \
  -am \
  -DskipTests \
  package
```

If those Maven commands succeed, the fresh-clone direct-host REPL build objective is satisfied.
