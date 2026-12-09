package com.lukeneedham.bikemode.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lukeneedham.bikemode.bike.BikeSettings
import com.lukeneedham.bikemode.generated.resources.Res
import com.lukeneedham.bikemode.generated.resources.settings_aliases
import com.lukeneedham.bikemode.generated.resources.settings_aliases_help
import com.lukeneedham.bikemode.generated.resources.settings_headset_missing
import com.lukeneedham.bikemode.generated.resources.settings_llm_api_key
import com.lukeneedham.bikemode.generated.resources.settings_llm_endpoint
import com.lukeneedham.bikemode.generated.resources.settings_llm_model
import com.lukeneedham.bikemode.generated.resources.settings_permissions_title
import com.lukeneedham.bikemode.generated.resources.settings_start
import com.lukeneedham.bikemode.generated.resources.settings_title
import com.lukeneedham.bikemode.permission.Permission
import com.lukeneedham.bikemode.ui.components.AppButton
import com.lukeneedham.bikemode.ui.components.AppTextField
import com.lukeneedham.bikemode.ui.components.PermissionRow
import com.lukeneedham.bikemode.ui.theme.AppTheme
import com.lukeneedham.common.ui.DebugButton
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/** All of the page's UI. `internal`: the screenshots of the app use it too. */
@Composable
internal fun SettingsPageContent(
    state: SettingsUiState,
    onOpenDebug: () -> Unit,
    onStartBikeMode: () -> Unit,
    onGrant: (Permission) -> Unit,
    onSettingsChange: (BikeSettings) -> Unit,
) {
    val theme = AppTheme.current
    val settings = state.settings
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BasicText(
            text = stringResource(Res.string.settings_title),
            style = TextStyle(
                color = theme.onBackground,
                fontFamily = theme.fontFamily,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
        AppButton(text = stringResource(Res.string.settings_start), onClick = onStartBikeMode)
        if (state.isHeadsetMissing) {
            BasicText(
                text = stringResource(Res.string.settings_headset_missing),
                style = TextStyle(color = theme.error, fontFamily = theme.fontFamily, fontSize = 15.sp, lineHeight = 20.sp),
            )
        }

        SectionTitle(stringResource(Res.string.settings_permissions_title))
        state.permissions.forEach { item ->
            PermissionRow(permission = item.permission, isGranted = item.isGranted, onGrant = { onGrant(item.permission) })
        }

        SectionTitle(stringResource(Res.string.settings_aliases))
        BasicText(
            text = stringResource(Res.string.settings_aliases_help),
            style = TextStyle(color = theme.outline, fontFamily = theme.fontFamily, fontSize = 13.sp, lineHeight = 18.sp),
        )
        AppTextField(
            label = stringResource(Res.string.settings_aliases),
            value = settings.aliasesText,
            onValueChange = { onSettingsChange(settings.copy(aliasesText = it)) },
            minLines = 4,
        )

        AppTextField(
            label = stringResource(Res.string.settings_llm_endpoint),
            value = settings.llmEndpoint,
            onValueChange = { onSettingsChange(settings.copy(llmEndpoint = it)) },
        )
        AppTextField(
            label = stringResource(Res.string.settings_llm_model),
            value = settings.llmModel,
            onValueChange = { onSettingsChange(settings.copy(llmModel = it)) },
        )
        AppTextField(
            label = stringResource(Res.string.settings_llm_api_key),
            value = settings.llmApiKey,
            onValueChange = { onSettingsChange(settings.copy(llmApiKey = it)) },
        )

        // Draws nothing unless debugging is on, so it stays in the layout for release builds
        if (state.isDebugEnabled) DebugButton(onClick = onOpenDebug)
    }
}

@Composable
private fun SectionTitle(text: String) {
    val theme = AppTheme.current
    BasicText(
        text = text,
        style = TextStyle(
            color = theme.onBackground,
            fontFamily = theme.fontFamily,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Medium,
        ),
    )
}

/** For Android Studio while building the page: debugging on. */
@Preview
@Composable
private fun Preview() {
    AppTheme {
        SettingsPageContent(
            state = SettingsUiState(
                isDebugEnabled = true,
                permissions = Permission.entries.map { PermissionItem(it, isGranted = it == Permission.Microphone) },
                settings = BikeSettings(aliasesText = "judith = Judith | 1 Example Road"),
            ),
            onOpenDebug = {},
            onStartBikeMode = {},
            onGrant = {},
            onSettingsChange = {},
        )
    }
}
