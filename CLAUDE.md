# Working in this project

`README.md` describes the fork, its branches and how to build it; this file is what an agent
needs on top of it.

## Where this fits

This fork is one of five repositories:

- [jfact](https://github.com/eccenca/jfact), [hermit-reasoner](https://github.com/eccenca/hermit-reasoner) and [elk-reasoner](https://github.com/eccenca/elk-reasoner) are forks of the reasoners, with fixes.
  Each publishes to the GitHub package registry of eccenca.
- [reasoner-orchestrator](https://github.com/eccenca/reasoner-orchestrator) is the command line
  program that drives all three, shaded into one jar.
- [cmem-plugin-reason](https://github.com/eccenca/cmem-plugin-reason) bundles that jar, and the
  dataintegration plugins image installs the plugin.

`CLAUDE.md` of reasoner-orchestrator describes the chain. A release here is picked up by bumping
`<elk.version>` in its `pom.xml`, so a fix reaches a customer only after a release there as well.

## Releasing

- `develop` is the default branch and tags are `v<version>`.
- A release is a `Release <version>` commit that sets the version in the pom and renames
  `## [Unreleased]` in `CHANGELOG.md` to `## [<version>] <date>`, then the tag on that commit,
  then a commit that adds `[Unreleased]` again.
- `release.yml` reuses the build of the tagged commit when it is green and runs `task check`
  itself otherwise, then publishes to the registry and creates the release.
- The entries of released versions are history: they keep the names and versions they had.

## Things that are not obvious

- `task build` runs `mvn verify`, not `package`: the sources jars are attached in the verify
  phase, and the `elk-sources` assembly of `elk-distribution-owlapi` fails without them.
- The Taskfile leaves out `elk-protege` and `elk-distribution-parent/elk-distribution-protege`
  through `MVN_PROJECTS`. Their build is also the only one that rewrites files that are in git
  (`p5.update.properties`, `p5.version-info.txt`).
- The javadoc is generated with `doclint` off; the javadoc of ELK does not pass its checks and
  every build would fail.
- A release needs a `<release>` entry for the new version in
  `elk-distribution-parent/elk-distribution-resources/src/changes/changes.xml`. The
  `maven-changes-plugin` checks it in the test phase, so the build fails without it.
- `elk-benchmark` and `elk-reasoner-tests` are directories without a `<module>` entry: nothing
  builds them.
- The GitHub package registry serves nothing anonymously, not even packages of a public
  repository: resolving these artifacts needs a token with `read:packages`. The workflows use
  the `GITHUB_TOKEN` of the run; a local build that resolves them needs a token of your own in
  `~/.m2/settings.xml`.
- There is no vulnerability scan here, on purpose: what this pom declares is not what is
  shipped, because reasoner-orchestrator replaces the versions before shading. Its `README.md`
  says so under "Software bill of materials".
- ELK is under the Apache License 2.0, but the releases of this repository are linked from
  inside the shipped jar next to those of the LGPL reasoners, so they have to stay reachable.
