package com.example.ui.screens.list

import androidx.collection.mutableFloatSetOf
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    allCategories: Set<String>,
    activeCategories: Set<String>,
    applyNewActiveCategories: (Set<String>) -> Unit,
    dismiss: () -> Unit
) {
    val newCategories = remember { mutableStateSetOf(*activeCategories.toTypedArray()) }
    ModalBottomSheet(
        onDismissRequest = dismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton({ newCategories.clear() }) {
                    Text("Clear")
                }
                Button({ newCategories.addAll(allCategories) }) {
                    Text("Select All")
                }
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(allCategories.sorted()) {
                    Card(onClick = {
                        if (newCategories.contains(it))
                            newCategories.remove(it)
                        else
                            newCategories.add(it)
                    }) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(it)
                            Checkbox(checked = newCategories.contains(it), onCheckedChange = null)
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(dismiss) {
                    Text("Cancel")
                }
                Button({
                    applyNewActiveCategories(newCategories)
                    dismiss()
                }) {
                    Text("Apply")
                }
            }
        }

    }
}