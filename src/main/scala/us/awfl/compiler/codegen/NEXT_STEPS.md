Re-enabling API and schema writing

Overview
- API and schema file generation are currently disabled to unblock workflow compilation.
- Files disabled: ApiFacade.scala, SchemaDeriver.scala (both commented out to stubs). TypesAndDefs provides no-op stubs. Main prints a notice and performs no schema/def file writes.

Goals when re-enabling
- Use the local workflow-utils JsonSchema for derivation.
- Avoid hard-coding ToolWorkflow; support any core.Workflow subclass with overridden type members Input/Result.
- Keep overrides to local/latest utils versions.

Recommended approaches

A) Runtime class-based derivation via utils (preferred)
1) In workflow-utils, expose a class-based entrypoint, e.g.:
   - JsonSchema.documentForWithKala(clazz: Class[?])(using KalaVibhaga): Map[String, Any]
2) Resolve <SubclassFqcn>.Input / <SubclassFqcn>.Result to concrete, loadable runtime classes:
   - Option A1: Enhance TypeInference to return both displayFqcn ("<Subclass>.Input") and concreteFqcn (e.g., "com.acme.MyInput").
   - Option A2: Use Scala 3 TASTy Inspector to read the class’s type members and find concrete aliases across parents.
3) In SchemaDeriver.deriveSchemaForFqcn:
   - Try Class.forName(concreteFqcn) with dot/dollar normalization for nested types.
   - Call workflow-utils JsonSchema.documentForWithKala(clazz) using a neutral Kala context (SegKala(null, null, null)).
   - Convert the Map to io.circe.JsonObject (anyToCirce helper).
4) In ApiFacade:
   - Prefer real derivation; otherwise, write placeholders (avoid containers-only heuristics unless needed).

B) Push schema knowledge into core.Workflow
1) In core.Workflow, expose either:
   - def inputSchema(using KalaVibhaga): io.circe.JsonObject
   - def resultSchema(using KalaVibhaga): io.circe.JsonObject
   or given instances for JsonSchema[Input] / JsonSchema[Result].
2) Implement using workflow-utils in the workflow module (where the compile-time types are known).
3) Compiler then simply calls those methods on the module instance (no registry, no reflection gymnastics).

C) TASTy-only resolution + class-based derivation
- If A1 is undesirable and utils provides class-based derivation, use Scala 3 tasty-inspector to translate <Subclass>.Input/Result to loadable FQCNs, then proceed as in A3.

Concrete re-enable steps
1) Restore SchemaDeriver.scala with a generic deriveSchemaForFqcn that:
   - Does not reference ToolWorkflow.
   - Uses class-based derivation from utils (A), or calls into core.Workflow methods (B).
2) Restore ApiFacade.scala to:
   - Call SchemaDeriver.deriveSchemaForFqcn for input/output types.
   - Write types/*.json and defs/*.yaml as before.
3) Switch TypesAndDefs back to delegate to workflows.codegen.ApiFacade.
4) Re-introduce ApiFacade calls in Main (ensureTypesFromBaseValues/WithRealSchema and writeWorkflowDef).
5) Compile and sanity-run. Ensure Kala context is provided: given KalaVibhaga = SegKala(null, null, null).

Notes
- Placeholders: When derivation fails, emit an explicit placeholder schema and a console warning.
- Nested/inner classes: Try both dot and dollar name variants when loading via Class.forName.
- Removal candidates: ExampleSchema.scala and legacy container heuristics can be trimmed once real derivation is stable.
- Version alignment: Keep Scala 3.4.2 and library versions aligned to avoid TASTy skew.
