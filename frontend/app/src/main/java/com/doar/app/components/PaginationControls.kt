import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.doar.app.components.CustomText

@Composable
fun PaginationControls(
    currentPage: Int,
    totalPages: Int,
    isLoading: Boolean,
    onFirst: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onLast: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        IconButton(
            onClick = onFirst,
            enabled = !isLoading && currentPage > 0
        ) {
            Icon(
                imageVector = Icons.Filled.FirstPage,
                contentDescription = "Primeira página",
                tint = if (!isLoading && currentPage > 0)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.outline
            )
        }

        IconButton(
            onClick = onPrev,
            enabled = !isLoading && currentPage > 0
        ) {
            Icon(
                imageVector = Icons.Filled.NavigateBefore,
                contentDescription = "Página anterior",
                tint = if (!isLoading && currentPage > 0)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.outline
            )
        }

        IconButton(
            onClick = onNext,
            enabled = !isLoading && currentPage < totalPages - 1
        ) {
            Icon(
                imageVector = Icons.Filled.NavigateNext,
                contentDescription = "Próxima página",
                tint = if (!isLoading && currentPage < totalPages - 1)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.outline
            )
        }

        IconButton(
            onClick = onLast,
            enabled = !isLoading && currentPage < totalPages - 1
        ) {
            Icon(
                imageVector = Icons.Filled.LastPage,
                contentDescription = "Última página",
                tint = if (!isLoading && currentPage < totalPages - 1)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.outline
            )
        }
    }

    if (isLoading) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator()
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        CustomText(
            text = "Página ${currentPage + 1} de $totalPages",
            color = MaterialTheme.colorScheme.tertiary
        )
    }
}
