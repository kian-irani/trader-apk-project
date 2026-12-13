package ir.trader.journal.domain.model

/**
 * Product-level module metadata. UI labels and icons intentionally live in localized UI resources.
 * Dependencies describe visibility/availability, never deletion of the module's stored data.
 */
data class AppModule(
    val id: String,
    val category: ModuleCategory,
    val dependencies: Set<String> = emptySet(),
    val defaultEnabled: Boolean = false,
)

enum class ModuleCategory { LIFE, WELLNESS, PRODUCTIVITY, TRADING, INSIGHTS }

data class AppModuleSelectionChange(
    val enabledModules: Set<String>,
    val enabledPrerequisiteIds: Set<String>,
    val disabledDependentIds: Set<String>,
)

/**
 * Single source of truth for module IDs and dependency semantics.
 *
 * Enabling a module enables its transitive dependencies. Disabling a module hides it
 * and every dependent module, but never deletes persisted records.
 */
object AppModuleRegistry {
    val modules: List<AppModule> = listOf(
        AppModule("planner", ModuleCategory.LIFE, defaultEnabled = true),
        AppModule("sleep", ModuleCategory.WELLNESS, defaultEnabled = true),
        AppModule("habits", ModuleCategory.WELLNESS),
        AppModule("fitness", ModuleCategory.WELLNESS),
        AppModule("study", ModuleCategory.PRODUCTIVITY),
        AppModule("personal", ModuleCategory.LIFE),
        AppModule("trading", ModuleCategory.TRADING, defaultEnabled = true),
        AppModule("journal", ModuleCategory.TRADING, dependencies = setOf("trading")),
        AppModule("reports", ModuleCategory.INSIGHTS, dependencies = setOf("planner", "trading")),
    )

    private val byId: Map<String, AppModule> = modules.associateBy(AppModule::id)
    val ids: Set<String> = byId.keys
    val defaults: Set<String> = modules.filter(AppModule::defaultEnabled).mapTo(linkedSetOf(), AppModule::id)

    init {
        require(byId.size == modules.size) { "Module IDs must be unique" }
        require(modules.all { module -> module.dependencies.all(ids::contains) }) {
            "Every module dependency must reference a registered module"
        }
        modules.forEach { module -> assertAcyclic(module.id, mutableSetOf(), mutableSetOf()) }
    }

    fun requireKnown(id: String) {
        require(id in byId) { "Unknown module: $id" }
    }

    /**
     * Repairs persisted selections from older or partially upgraded app versions.
     * Unknown IDs are ignored, while dependencies of every recognized module are restored.
     */
    fun normalizeStored(requested: Set<String>): Set<String> =
        resolveEnabled(requested.filterTo(linkedSetOf(), ids::contains))
    fun resolveEnabled(requested: Set<String>): Set<String> {
        require(requested.all(ids::contains)) { "Enabled modules contain unknown IDs" }
        val resolved = linkedSetOf<String>()
        fun include(id: String) {
            if (id in resolved) return
            byId.getValue(id).dependencies.sorted().forEach(::include)
            resolved += id
        }
        requested.sorted().forEach(::include)
        return resolved
    }

    fun enable(current: Set<String>, moduleId: String): Set<String> {
        requireKnown(moduleId)
        return resolveEnabled(current + moduleId)
    }

    fun disable(current: Set<String>, moduleId: String): Set<String> {
        requireKnown(moduleId)
        val enabled = resolveEnabled(current)
        val removed = linkedSetOf(moduleId)
        var changed: Boolean
        do {
            changed = false
            enabled.forEach { candidate ->
                if (candidate !in removed && byId.getValue(candidate).dependencies.any(removed::contains)) {
                    changed = removed.add(candidate) || changed
                }
            }
        } while (changed)
        return enabled - removed
    }

    fun changeSelection(
        current: Set<String>,
        moduleId: String,
        enabled: Boolean,
    ): AppModuleSelectionChange {
        requireKnown(moduleId)
        val before = resolveEnabled(current)
        val updated = if (enabled) enable(before, moduleId) else disable(before, moduleId)
        return AppModuleSelectionChange(
            enabledModules = updated,
            enabledPrerequisiteIds = (updated - before - moduleId).sorted().toCollection(linkedSetOf()),
            disabledDependentIds = (before - updated - moduleId).sorted().toCollection(linkedSetOf()),
        )
    }

    private fun assertAcyclic(id: String, visiting: MutableSet<String>, visited: MutableSet<String>) {
        if (id in visited) return
        require(visiting.add(id)) { "Module dependency cycle includes: $id" }
        byId.getValue(id).dependencies.forEach { assertAcyclic(it, visiting, visited) }
        visiting.remove(id)
        visited.add(id)
    }
}
