package us.awfl.compiler

import io.circe.JsonObject
import java.nio.file.Path
import us.awfl.dsl.BaseValue

// Temporarily disabled compatibility shim. API/schema generation is off to unblock compilation.
// These stubs keep source-compatibility but perform no work.
object TypesAndDefs {
  def deriveSchemaForType(typeFqcn: String): Option[JsonObject] = None

  def ensureTypesWithRealSchema(
    typesDir: Path,
    inSchemaName: String,
    outSchemaName: String,
    inputTypeOpt: Option[String],
    outputTypeOpt: Option[String]
  ): Unit = ()

  def ensureTypesFromBaseValues(
    typesDir: Path,
    inSchemaName: String,
    outSchemaName: String,
    inputTypeOpt: Option[String],
    outputTypeOpt: Option[String],
    inputValueOpt: Option[BaseValue[?]],
    outputValueOpt: Option[BaseValue[?]]
  ): Unit = ()

  def writeWorkflowDef(
    defsDir: Path,
    typesDir: Path,
    defName: String,
    inputTypeOpt: Option[String],
    outputTypeOpt: Option[String],
    inSchemaName: String,
    outSchemaName: String
  ): Unit = ()
}
