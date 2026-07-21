package dev.materii.gloom.ui.screen.explorer.viewers

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.materii.gloom.gql.fragment.RepoFile
import dev.materii.gloom.ui.screen.explorer.component.PdfPage
import dev.zt64.compose.pdf.PdfLoadState
import dev.zt64.compose.pdf.component.PdfVerticalPager
import dev.zt64.compose.pdf.rememberPdfState
import java.net.URI

@Composable
@Suppress("ModifierMissing")
fun PdfFileViewer(
    pdfFile: RepoFile.OnPdfFileType
) {
    pdfFile.url?.let { url ->
        val pdfState = rememberPdfState(URI(url))
        val loadState by pdfState.loadState.collectAsState()
        val pagerState = rememberPagerState { pdfState.pageCount }

        Box(
            modifier = Modifier
                .background(Color.Black)
                .fillMaxSize()
        ) {
            PdfVerticalPager(
                state = pdfState,
                pagerState = pagerState,
                page = { page ->
                    PdfPage(
                        pdfState = pdfState,
                        page = page
                    )
                },
                modifier = Modifier.fillMaxSize()
            )

            if (loadState == PdfLoadState.Loaded) {
                Text(
                    text = "${pagerState.currentPage + 1} / ${pdfState.pageCount}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .systemBarsPadding()
                        .padding(16.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .animateContentSize()
                )
            }
        }
    }
}