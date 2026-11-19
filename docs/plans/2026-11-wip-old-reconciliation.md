# Compiler `wip-old` reconciliation (2026-11-19)

Source: `wip-old` 73cd076; target: `main` 611c4a4. **Decision: no compiler branch merge is needed for the reconciliation.**

The historical branch comments out `ApiFacade.scala` and `SchemaDeriver.scala`, makes `TypesAndDefs` methods no-ops and stops writing API/JSON schema definitions. Those changes were temporary scaffolding for the experimental workflow build. They are **not** a prerequisite to current AWFL or the proposed typed-tool architecture. Do not implement the old `NEXT_STEPS.md` proposal as part of this project and do not disable the existing main functionality.

## Scope

- **Discard:** no-op `ApiFacade`, disabled type/definition generation, historical `NEXT_STEPS.md`, unrelated Scala/build/version churn and stale `ToolWorkflow.Input/Result` assumptions.
- **Optional follow-up only:** The change in `TypeInference.scala` from base `ToolWorkflow.Input/Result` to subclass-specific types may solve a genuine type naming defect. Evaluate with a small explicit subclass fixture and inspect output in both old and current flows. Keep only if demonstrably correct and needed; the project can finish without it.
- **Mandatory integration test elsewhere:** Current `compiler-rust` must compile DSL-generated typed branches and the refactored agent workflow. `compiler-yaml` remains unchanged unless a concrete current consumer needs it. Do not make Google Workflows YAML a testing or deployment dependency.

## Verification checklist

1. Snapshot what current main writes (workflow YAML, schemas, definitions) for a tiny fixture; ensure reconciliation does not delete/change outputs unexpectedly.
2. Run ordinary `sbt test` in this compiler after any optional changes; check that the existing build pipeline remains intact.
3. Gate new DSL and workflows features using **native Rust compilation and execution**, with idempotent recovery and stable effects, in the respective repositories.
4. Revisit schema-file generation only under a separate user requirement; `workflow-utils.JsonSchema` is an *in-memory tool-schema* effort, not an obligation to generate compiler artifacts.

**Exit criterion:** no compiler changes required unless a reproducible current-runtime defect mandates one. Prefer closing this repo as **no-op**.
