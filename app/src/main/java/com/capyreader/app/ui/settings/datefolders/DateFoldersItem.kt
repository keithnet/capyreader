package com.capyreader.app.ui.settings.datefolders

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.Dialog
import com.capyreader.app.R
import com.capyreader.app.ui.components.DialogCard
import com.jocmp.capy.DateRange
import com.jocmp.capy.DateSearchFolder

@Composable
fun DateFoldersItem(
    showToday: Boolean,
    folders: List<DateSearchFolder>,
    onToggleToday: (Boolean) -> Unit,
    onToggleFolder: (id: String, enabled: Boolean) -> Unit,
    onAddFolder: (name: String, range: DateRange) -> Unit,
    onRemoveFolder: (id: String) -> Unit,
) {
    val (isOpen, setOpen) = remember { mutableStateOf(false) }

    val dismiss = { setOpen(false) }

    Box(
        Modifier.clickable {
            setOpen(true)
        }
    ) {
        ListItem(
            headlineContent = { Text(stringResource(R.string.date_folders_title)) },
            supportingContent = { Text(stringResource(R.string.date_folders_supporting_text)) }
        )
    }

    if (isOpen) {
        Dialog(onDismissRequest = dismiss) {
            DialogCard {
                DateFoldersView(
                    showToday = showToday,
                    folders = folders,
                    onToggleToday = onToggleToday,
                    onToggleFolder = onToggleFolder,
                    onAddFolder = onAddFolder,
                    onRemoveFolder = onRemoveFolder,
                )
            }
        }
    }
}
