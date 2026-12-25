package com.lordreset.fnb58.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R

/** The filled fraction of a star row, 0..1. Pure, so it is unit-tested. */
fun ratingFraction(rating: Int, stars: Int): Float =
    if (stars <= 0) 0f else (rating.toFloat() / stars).coerceIn(0f, 1f)

/**
 * A tappable star rating: each star sets the value up to it, the filled stars
 * use the primary colour and the rest a muted outline tone.
 */
@Composable
fun RatingStars(
    rating: Int,
    onRatingChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    stars: Int = 5,
) = RatingStarsBackend(rating = rating, onRatingChange = onRatingChange, modifier = modifier, stars = stars)

// Backends: the bodies behind the one-line presets above.

@Composable
fun RatingStarsBackend(rating: Int, onRatingChange: (Int) -> Unit, modifier: Modifier, stars: Int) {
    val colors = MaterialTheme.colorScheme
    Row(modifier) {
        repeat(stars) { index ->
            IconButton(onClick = { onRatingChange(index + 1) }) {
                Icon(
                    painterResource(R.drawable.ic_star),
                    contentDescription = "Rate ${index + 1} of $stars",
                    modifier = Modifier.size(Space.Deep),
                    tint = if (index < rating) colors.primary else colors.outlineVariant,
                )
            }
        }
    }
}
