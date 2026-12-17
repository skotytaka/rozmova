package app.rozmova.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.rozmova.core.Lang
import app.rozmova.engine.Text as TextEngine
import app.rozmova.ui.theme.Palette

/** App-wide actions any screen can trigger. */
class AppActions(
    val speak: (String) -> Unit,
    val listen: (onResult: (String) -> Unit) -> Unit,
    val lookup: (word: String, sentence: String?) -> Unit,
)

val LocalActions = compositionLocalOf { AppActions({}, {}, { _, _ -> }) }
val LocalLang = compositionLocalOf { Lang.UK }

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    accent: Color? = null,
    padding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(Palette.Card, Color(0xFF0F1626))))
            .border(1.dp, Palette.Border, shape)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier),
    ) {
        if (accent != null) Box(Modifier.width(4.dp).fillMaxHeight().background(accent))
        Column(Modifier.fillMaxWidth().padding(padding), content = content)
    }
}

/** A course-language sentence where every word is tappable and opens the word sheet. */
@Composable
fun StudyText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    color: Color = Palette.Text,
    linkColor: Color = Palette.EmeraldSoft,
) {
    val actions = LocalActions.current
    val annotated = remember(text, linkColor) {
        val styles = TextLinkStyles(
            style = SpanStyle(textDecoration = TextDecoration.Underline, color = color),
            pressedStyle = SpanStyle(background = Palette.Emerald.copy(alpha = 0.25f), color = linkColor),
        )
        buildAnnotatedString {
            for (segment in TextEngine.segments(text)) {
                if (segment.isWord) {
                    withLink(LinkAnnotation.Clickable(segment.text, styles) { actions.lookup(segment.text, text) }) {
                        append(segment.text)
                    }
                } else {
                    append(segment.text)
                }
            }
        }
    }
    Text(annotated, modifier, style = style.copy(color = color, textDecoration = null))
}

@Composable
fun Pill(
    text: String,
    selected: Boolean = false,
    modifier: Modifier = Modifier,
    tint: Color = Palette.Emerald,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier
            .clip(shape)
            .background(if (selected) tint.copy(alpha = 0.2f) else Palette.Card)
            .border(1.dp, if (selected) tint.copy(alpha = 0.5f) else Palette.Border, shape)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
            color = if (selected) tint else Palette.Text,
        )
    }
}

@Composable
fun Tag(text: String, tint: Color = Palette.Emerald) {
    Text(
        text,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(tint.copy(alpha = 0.14f))
            .border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 9.dp, vertical = 2.dp),
        style = MaterialTheme.typography.labelSmall,
        color = tint,
    )
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    brush: Brush = Palette.Accent,
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier
            .clip(shape)
            .background(if (enabled) brush else SolidColor(Palette.CardHover))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 15.sp),
            color = if (enabled) Palette.Ink else Palette.Faint,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun SoftButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Palette.Cyan,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier
            .clip(shape)
            .background(tint.copy(alpha = if (enabled) 0.14f else 0.05f))
            .border(1.dp, tint.copy(alpha = 0.32f), shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = if (enabled) tint else Palette.Faint)
    }
}

/** Round emoji button with an accessible label. */
@Composable
fun IconBubble(
    emoji: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Int = 40,
    background: Color = Palette.Panel,
) {
    Box(
        modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(background)
            .border(1.dp, Palette.Border, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Text(emoji, fontSize = (size * 0.42f).sp)
    }
}

@Composable
fun SpeakButton(text: String, label: String, modifier: Modifier = Modifier, size: Int = 34) {
    val actions = LocalActions.current
    IconBubble("🔊", label, { actions.speak(text) }, modifier, size)
}

@Composable
fun ProgressBar(progress: Float, modifier: Modifier = Modifier, brush: Brush = Palette.Progress, height: Int = 8) {
    Box(
        modifier
            .height(height.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF1E293B)),
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0.04f, 1f))
                .height(height.dp)
                .clip(RoundedCornerShape(50))
                .background(brush),
        )
    }
}

@Composable
fun Field(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = 4,
    imeAction: ImeAction = ImeAction.Default,
    onDone: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = { Text(placeholder, color = Palette.Faint) },
        singleLine = singleLine,
        minLines = minLines,
        maxLines = if (singleLine) 1 else maxLines,
        shape = RoundedCornerShape(14.dp),
        trailingIcon = trailing,
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        keyboardActions = KeyboardActions(onAny = { onDone?.invoke() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Palette.Emerald,
            unfocusedBorderColor = Palette.Border,
            focusedContainerColor = Palette.Card,
            unfocusedContainerColor = Palette.Card,
            cursorColor = Palette.Emerald,
        ),
    )
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, color: Color = Palette.Text) {
    Text(text, modifier, style = MaterialTheme.typography.titleMedium, color = color)
}

@Composable
fun Caption(text: String, modifier: Modifier = Modifier, color: Color = Palette.Muted) {
    Text(text, modifier, style = MaterialTheme.typography.bodySmall, color = color)
}

@Composable
fun Hint(text: String, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("💡", fontSize = 13.sp)
        Text(text, style = MaterialTheme.typography.bodySmall, color = Palette.Amber.copy(alpha = 0.92f))
    }
}
