# REPL From Fresh Clone

This guide is for getting the Legend REPL running from the command line after a fresh clone, without installing Java or Maven on the host.

## Scope

This workflow uses:

- `podman`
- the repo-local wrapper `./tools/repl-dev`
- the repo-local `.devcontainer` setup if you want editor integration later

## Branch Requirement

If you want the currently working command-line REPL flow described here, do not start from plain `master` alone.

Use a branch or commit that includes at least:

- `accc4ccb3d` `Add PMCD CLI and fast REPL launch workflow`
- `4f00a532b5` `Fix REPL wrapper launch path`

Why:

- plain `master` has the initial Podman wrapper, but does not have the PMCD compile CLI
- plain `master` also does not have the interactive REPL launch fix that switches from Maven `exec:java` to the app-assembly classpath model

If these commits are not merged yet, check out the working branch first:

```sh
git checkout codex/repl-dev-pmcd-cli
```

## Prerequisite

- `podman`

No host JDK or Maven install is required.

## Fresh Clone Steps

From the outer repo:

```sh
cd code/legend-engine
git checkout codex/repl-dev-pmcd-cli
./tools/repl-dev doctor
./tools/repl-dev pull-image
./tools/repl-dev run-repl-client
```

That first `run-repl-client` call does two things:

1. bootstraps the required Maven artifacts into the repo-local cache
2. launches the interactive REPL

Exit the REPL with:

```sh
exit
```

## Repeated Launch

After the first bootstrap completes, use the cheaper path:

```sh
./tools/repl-dev launch-repl-client
```

## PMCD CLI

The same branch also exposes the non-interactive PMCD compiler:

```sh
./tools/repl-dev pmcd-compile --pmcd path/to/model.pmcd.json --pretty
./tools/repl-dev launch-pmcd-compile --pmcd path/to/model.pmcd.json --pretty
cat path/to/model.pmcd.json | ./tools/repl-dev pmcd-compile --pmcd -
```

## Expected Timings

On the current machine and cache state:

- first bootstrap + launch: about `19-20 min`
- repeated `launch-repl-client`: about `15-20s`
- repeated `launch-pmcd-compile --help`: about `1-3s`

These are not hard guarantees, but they are realistic working numbers from this repo checkout.

## Notes

- the wrapper stores Maven artifacts under `.cache/home/.m2`
- the interactive REPL now stores its home/history under `.cache/home/.legend/repl`
- the wrapper currently defaults to `MAVEN_OPTS=-Xmx8g`
- the wrapper disables SELinux labeling for rootless Podman on this Bazzite host

## If You Must Stay On Master

If you stay on plain `master`, the repo-local Podman workflow exists, but the full command set from this guide does not.

Missing from `master` relative to this guide:

- the PMCD compile CLI
- the fixed interactive REPL wrapper launch path
- the latest docs that describe the fixed path

So the short answer is: yes, if you want the exact working flow above, you need the code changes from `codex/repl-dev-pmcd-cli` or the equivalent commits merged onto `master`.
