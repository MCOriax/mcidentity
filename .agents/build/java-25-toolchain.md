---
name: Java 25 Toolchain
description: How MCIdentity provisions its Java 25 toolchain and the language-level rule for code in this repository.
tags:
  - agents/domain
  - area/build
related:
  - "[[gradle-multi-project-rules]]"
source-paths:
  - build.gradle
  - settings.gradle
updated: 2026-12-04
---

# Java 25 Toolchain

Every module builds and tests against a Java 25 toolchain provisioned by Gradle.

## Facts

- The Java 25 toolchain is configured by the `io.github.mcengine.build-logic`
  convention plugin applied in the root `build.gradle` (see the comment at the top of
  that file).
- The `org.gradle.toolchains.foojay-resolver-convention` plugin (version `1.0.0`, in
  `settings.gradle`) downloads the JDK when it is not installed.

## Rules and Invariants

- Java 25 is the single supported baseline. Do not lower the language level or add
  multi-release fallbacks.
- Keep toolchain configuration in the Gradle build; do not rely on the ambient system JDK.
