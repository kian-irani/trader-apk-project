package ir.trader.journal.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.domain.model.AppModule
import ir.trader.journal.domain.model.ModuleCategory
import ir.trader.journal.ui.theme.TraderSpacing

@Composable
internal fun SettingsModulesSection(
    modules: List<AppModule>,
    enabledModules: Set<String>,
    dependencyNotice: String?,
    onModuleEnabled: (String, Boolean) -> Unit,
) {
    Text(stringResource(R.string.v2_modules_section_title), style = MaterialTheme.typography.titleMedium)
    ModuleCategory.entries.forEach { category ->
        val categoryModules = modules.filter { it.category == category }
        if (categoryModules.isNotEmpty()) {
            Card(
                Modifier
                    .fillMaxWidth()
                    .testTag("settings_module_category_${category.name.lowercase()}"),
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                ) {
                    Text(
                        stringResource(moduleCategoryTitleResource(category)),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    categoryModules.forEach { module ->
                        Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                            SettingSwitch(
                                stringResource(moduleTitleResource(module.id)),
                                module.id in enabledModules,
                                onCheckedChange = { onModuleEnabled(module.id, it) },
                                switchTag = "settings_module_${module.id}",
                            )
                            Text(
                                stringResource(moduleDescriptionResource(module.id)),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }
    }
    dependencyNotice?.let {
        Text(
            it,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.testTag("settings_module_dependency_notice"),
        )
    }
    Text(
        stringResource(R.string.v2_modules_disabled_notice),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodySmall,
    )
}
