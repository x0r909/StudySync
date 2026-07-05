package com.augiearistitosudiarto.studysync.core.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.augiearistitosudiarto.studysync.core.ui.theme.Dimens
import com.augiearistitosudiarto.studysync.data.model.User

@Composable
fun AssigneePicker(
    members: List<User>,
    selectedUid: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Dimens.itemGap),
    ) {
        item {
            AssigneeOption(
                photoUrl = null,
                name = "-",
                label = "Tidak ada",
                selected = selectedUid == null,
                onClick = { onSelect(null) },
            )
        }
        items(members, key = { it.uid }) { member ->
            AssigneeOption(
                photoUrl = member.photoUrl,
                name = member.name,
                label = member.name.split(" ").first(),
                selected = selectedUid == member.uid,
                onClick = { onSelect(member.uid) },
            )
        }
    }
}

@Composable
private fun AssigneeOption(
    photoUrl: String?,
    name: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(Dimens.itemGap / 2),
    ) {
        AvatarImage(
            photoUrl = photoUrl,
            name = name,
            size = Dimens.avatarLg,
            modifier = if (selected) {
                Modifier.clip(MaterialTheme.shapes.extraLarge)
            } else {
                Modifier
            },
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) colors.primary else colors.onSurface,
        )
    }
}
