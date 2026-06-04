# Upgrade Plan: gestao-projetos (20260527170900)

- **Generated**: 2026-05-27 17:09:00
- **HEAD Branch**: N/A
- **HEAD Commit ID**: N/A

## Available Tools

**JDKs**
- JDK 17.0.19: C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot (current project JDK)
- JDK 21: **<TO_BE_INSTALLED>** (required by steps that verify target JDK)

**Build Tools**
- Maven (project-local): tools/apache-maven-3.9.6 (use: tools/apache-maven-3.9.6/bin/mvn.cmd)
- Maven Wrapper: not present

## Guidelines

> Note: You can add any specific guidelines or constraints for the upgrade process here if needed, bullet points are preferred.

## Options

- Working branch: modernize/java-20260527140730
- Run tests before and after the upgrade: true

## Upgrade Goals

- Java: 21 (latest LTS requested)

## Technology Stack

| Technology/Dependency    | Current | Min Compatible | Why Incompatible |
| ------------------------ | ------- | -------------- | ---------------- |
| Java                     | 17      | 21             | User requested upgrade to Java 21 (LTS)
| Spring Boot (parent)     | 3.3.5   | 3.3.5          | 3.3.x supports Java 21; no SB upgrade required for JDK change
| Maven (project-local)    | 3.9.6   | 3.9.6          | OK — use project-local Maven
| maven-compiler-plugin    | managed | 3.11+ rec.    | Ensure plugin supports release 21 (parent manages plugin)

## Derived Upgrades

- No Spring Boot version bump required for Java 21 — keep `spring-boot-starter-parent:3.3.5`.
- Ensure `maven-compiler-plugin`/parent handles `java.version=21` (parent should manage compatible plugin).

## Impact Analysis

### Dependency Changes

| File | Dependency | Current | Action | Target | Reason |
|------|-----------|---------|--------|--------|--------|
| pom.xml | java.version property | 17 | upgrade | 21 | User requested Java 21 runtime

### Source Code Changes

No source-level package rename (javax→jakarta) or Spring major upgrade required; no source edits expected for this Java-only bump assuming code is Java 11+/17-compatible.

### Configuration Changes

- `pom.xml`: update `<java.version>` from `17` to `21`.
- Optionally update any developer docs (`README.md`) to mention required JDK 21.

### CI/CD Changes

- If CI pipelines or Dockerfiles pin Java 17, update them to Java 21. (No CI files detected inside repo root in this workspace scan.)

### Risks & Warnings

- Reflection into JDK internals or use of removed modules (JAXB, javax.activation, etc.) may compile but fail at runtime on stricter JDK 21 unless modules are added. Mitigation: run full test suite under JDK 21 and fix failures; add `--add-opens` only as temporary workaround.
- Local environment currently has JDK 17 only; JDK 21 will be installed during execution (marked `<TO_BE_INSTALLED>`). If install fails, follow-up will require manual JDK install.
- Repository has no version control detected on this host; changes will NOT be committed to git here. Manual commits will be required after enabling git in the environment.

## Upgrade Steps

- Step 1: Setup Environment
  - **Rationale**: JDK 21 is required to compile and verify the target runtime.
  - **Changes to Make**: Install JDK 21 on the host via the automated installer.
  - **Verification**: `java -version` shows 21. Use `tools/apache-maven-3.9.6/bin/mvn.cmd` as the build tool.

- Step 2: Baseline (current JDK 17)
  - **Rationale**: Capture current compilation/test status to compare post-upgrade.
  - **Changes to Make**: None to source; run baseline build and tests with JDK 17 using project-local Maven.
  - **Verification**: `tools/apache-maven-3.9.6/bin/mvn.cmd -q -DskipTests=false clean test-compile && tools/apache-maven-3.9.6/bin/mvn.cmd -q test` (expected: baseline pass/fail recorded)

- Step 3: Apply Java target bump
  - **Rationale**: Switch project to build for Java 21.
  - **Changes to Make**: Edit `pom.xml` to set `<java.version>21</java.version>`.
  - **Verification**: Build & compile using JDK 21: `mvn -q clean test-compile` (JDK21)

- Step 4: Verification under Java 21
  - **Rationale**: Ensure compilation and tests succeed on target JDK.
  - **Changes to Make**: Fix any compile/test failures discovered; adjust dependencies or add JVM args if necessary.
  - **Verification**: `mvn -q clean test` under JDK 21 until tests pass.

- Step 5: Final Validation & Artifacts
  - **Rationale**: Produce final status, save artifacts and migration notes.
  - **Changes to Make**: Write `progress.md`, `summary.md`, and save all modified files under `.github/modernize/projeto/` plus the plan in the session folder.
  - **Verification**: All steps completed and tests pass under JDK 21.


---

Notes about version control:
- No version control (git) detected on this host; the plan will proceed but changes will not be committed. The `Working branch` requested (`modernize/java-20260527140730`) could not be created locally. Please run `git init` / `git remote add` and commit the produced changes manually or enable git in the environment before re-running a version-controlled flow.
