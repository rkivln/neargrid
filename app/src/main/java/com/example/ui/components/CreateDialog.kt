package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.CobaltGlow
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.DarkGlassCard
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ElevatedGlassSurface
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.FieryCoral
import com.example.ui.theme.FieryCoralGlow
import com.example.ui.theme.FieryCoralSoft
import com.example.ui.theme.HairlineGlassBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SubtleGlassDivider
import com.example.ui.theme.AuraKickerStyle

private data class QuickAlertTemplate(
    val label: String,
    val title: String,
    val category: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateIntentSheet(
    initialType: String,
    defaultAreaName: String = "",
    onDismiss: () -> Unit,
    onCreateNeed: (title: String, desc: String, category: String, urgency: String, expiryHours: Int, mediaUris: List<String>, mediaTypes: List<String>) -> Unit,
    onCreateOffer: (title: String, desc: String, category: String, expiryHours: Int, mediaUris: List<String>, mediaTypes: List<String>) -> Unit,
    onCreateIssue: (title: String, desc: String, location: String, category: String, mediaUris: List<String>, mediaTypes: List<String>) -> Unit,
    onCreateMeetup: (title: String, desc: String, category: String, hours: Int, mediaUris: List<String>, mediaTypes: List<String>) -> Unit = { _, _, _, _, _, _ -> }
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // 0 = Alert / Civic Issue (default), 1 = Need Help, 2 = Offer Help
    var selectedTab by remember {
        mutableIntStateOf(
            when (initialType) {
                "NEED" -> 1
                "OFFER" -> 2
                else -> 0
            }
        )
    }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var locationOrSpot by remember(defaultAreaName) { mutableStateOf(defaultAreaName) }
    var selectedIssueCategory by remember { mutableStateOf("SAFETY") }
    var selectedPostCategory by remember { mutableStateOf("HELP") }
    var selectedUrgency by remember { mutableStateOf("URGENT") }
    var selectedExpiryHours by remember { mutableIntStateOf(24) }

    val mediaUris = remember { mutableStateListOf<String>() }
    val mediaTypes = remember { mutableStateListOf<String>() }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(5)
    ) { uris ->
        uris.forEach { uri ->
            val uStr = uri.toString()
            if (!mediaUris.contains(uStr)) {
                mediaUris.add(uStr)
                val isVideo = uStr.contains("video", ignoreCase = true) || uStr.endsWith(".mp4", ignoreCase = true)
                mediaTypes.add(if (isVideo) "VIDEO" else "IMAGE")
            }
        }
    }

    val issueTemplates = remember {
        listOf(
            QuickAlertTemplate("Safety Watch", "Safety concern reported near block", "SAFETY"),
            QuickAlertTemplate("Streetlight Out", "Streetlight outage on corner", "LIGHTING"),
            QuickAlertTemplate("Road Hazard", "Road obstruction / pothole hazard", "ROADS"),
            QuickAlertTemplate("Sanitation", "Overflowing bin or debris cleanup", "SANITATION")
        )
    }

    val issueCategories = listOf("SAFETY", "LIGHTING", "ROADS", "SANITATION", "PARKS", "OTHER")
    val postCategories = listOf("HELP", "TOOLS", "HOUSEHOLD", "STUDY", "SPORTS")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianCanvas,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "1-STEP DISPATCH",
                        style = AuraKickerStyle,
                        color = if (selectedTab == 0) FieryCoralGlow else CobaltGlow
                    )
                    Text(
                        text = when (selectedTab) {
                            0 -> "Report Safety or Civic Alert"
                            1 -> "Request Neighbor Help"
                            else -> "Offer Local Support"
                        },
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = PureWhite
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Published live to nearby neighbors with stage tracking",
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 12.sp,
                        color = MutedSlate
                    )
                }
                CircularOutlineIconButton(
                    icon = Icons.Default.Close,
                    contentDescription = "Close",
                    onClick = onDismiss,
                    size = 48.dp,
                    modifier = Modifier.testTag("close_create_sheet")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(thickness = 1.dp, color = SubtleGlassDivider)
            Spacer(modifier = Modifier.height(14.dp))

            // 3-Mode Quick Selector: Alert (default) | Need | Offer
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                color = ElevatedGlassSurface,
                border = BorderStroke(1.dp, HairlineGlassBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val tabs = listOf("Alert / Civic", "Need Help", "Offer Help")
                    tabs.forEachIndexed { idx, label ->
                        val isSelected = selectedTab == idx
                        val activeBg = when (idx) {
                            0 -> FieryCoral
                            1 -> ElectricCobalt
                            else -> EmeraldMint
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) activeBg else Color.Transparent)
                                .clickable { selectedTab = idx }
                                .testTag("dispatch_mode_tab_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp,
                                color = if (isSelected) PureWhite else MutedSlate
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Privacy Guarantee Banner
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = EmeraldSoft,
                border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = EmeraldLight,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Privacy shield active: Your exact home address is never exposed.",
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = ObsidianInk
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (selectedTab == 0) {
                Text(
                    text = "QUICK TEMPLATES",
                    style = AuraKickerStyle,
                    color = MutedSlate
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(issueTemplates) { tpl ->
                        Surface(
                            shape = CircleShape,
                            color = CobaltSoft,
                            border = BorderStroke(1.dp, ElectricCobalt.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    title = tpl.title
                                    selectedIssueCategory = tpl.category
                                }
                                .testTag("quick_template_${tpl.category.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = tpl.label,
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = PureWhite
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            val darkFieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricCobalt,
                unfocusedBorderColor = HairlineGlassBorder,
                focusedTextColor = PureWhite,
                unfocusedTextColor = ObsidianInk,
                focusedContainerColor = ElevatedGlassSurface,
                unfocusedContainerColor = ElevatedGlassSurface,
                focusedLabelColor = CobaltGlow,
                unfocusedLabelColor = MutedSlate
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = {
                    Text(
                        when (selectedTab) {
                            0 -> "Alert or issue headline (e.g. Streetlamp out on 4th Ave)"
                            1 -> "What help do you need?"
                            else -> "What support or resource can you offer?"
                        },
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 12.sp
                    )
                },
                colors = darkFieldColors,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_title_input"),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Context, landmarks or safety notes (optional)", fontFamily = PlusJakartaFontFamily, fontSize = 12.sp) },
                colors = darkFieldColors,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_desc_input"),
                minLines = 2,
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedTab == 0) {
                OutlinedTextField(
                    value = locationOrSpot,
                    onValueChange = { locationOrSpot = it },
                    label = { Text("Cross street or area snippet", fontFamily = PlusJakartaFontFamily, fontSize = 12.sp) },
                    colors = darkFieldColors,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_location_input"),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            Text(
                text = "CATEGORY",
                style = AuraKickerStyle,
                color = MutedSlate
            )
            Spacer(modifier = Modifier.height(6.dp))
            val activeCategories = if (selectedTab == 0) issueCategories else postCategories
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(activeCategories) { _, cat ->
                    val isSelected = if (selectedTab == 0) selectedIssueCategory == cat else selectedPostCategory == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            if (selectedTab == 0) selectedIssueCategory = cat else selectedPostCategory = cat
                        },
                        label = {
                            Text(
                                cat.lowercase().replaceFirstChar { it.uppercase() },
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CobaltSoft,
                            selectedLabelColor = PureWhite,
                            containerColor = ElevatedGlassSurface,
                            labelColor = MutedSlate
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = if (isSelected) ElectricCobalt else HairlineGlassBorder,
                            enabled = true,
                            selected = isSelected
                        ),
                        shape = CircleShape,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("category_chip_$cat")
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (selectedTab == 1) {
                Text(
                    text = "URGENCY LEVEL",
                    style = AuraKickerStyle,
                    color = MutedSlate
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("NORMAL" to "Normal", "TIME_SENSITIVE" to "Soon", "URGENT" to "Urgent").forEach { (urg, label) ->
                        val isSelected = selectedUrgency == urg
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedUrgency = urg },
                            label = {
                                Text(
                                    label,
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FieryCoralSoft,
                                selectedLabelColor = FieryCoralGlow,
                                containerColor = ElevatedGlassSurface,
                                labelColor = MutedSlate
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                borderColor = if (isSelected) FieryCoral else HairlineGlassBorder,
                                enabled = true,
                                selected = isSelected
                            ),
                            shape = CircleShape,
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (selectedTab != 0) {
                Text(
                    text = "AUTO-EXPIRES AFTER",
                    style = AuraKickerStyle,
                    color = MutedSlate
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(6 to "6h", 24 to "24h", 72 to "3d").forEach { (hours, label) ->
                        val isSelected = selectedExpiryHours == hours
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedExpiryHours = hours },
                            label = {
                                Text(
                                    label,
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldSoft,
                                selectedLabelColor = EmeraldLight,
                                containerColor = ElevatedGlassSurface,
                                labelColor = MutedSlate
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                borderColor = if (isSelected) EmeraldMint else HairlineGlassBorder,
                                enabled = true,
                                selected = isSelected
                            ),
                            shape = CircleShape,
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            GlassSecondaryPillButton(
                text = if (mediaUris.isEmpty()) "Attach Photo or Clip" else "Add Media (${mediaUris.size}/5)",
                icon = Icons.Default.AddPhotoAlternate,
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_photos_videos_button")
            )

            if (mediaUris.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(mediaUris) { index, uriStr ->
                        val isVideo = mediaTypes.getOrNull(index) == "VIDEO"
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(ElevatedGlassSurface)
                                .border(1.dp, HairlineGlassBorder, RoundedCornerShape(14.dp))
                        ) {
                            AsyncImage(
                                model = uriStr,
                                contentDescription = "Media preview $index",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )

                            if (isVideo) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.35f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Videocam,
                                        contentDescription = "Video",
                                        tint = PureWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(ObsidianCanvas.copy(alpha = 0.85f))
                                    .clickable {
                                        mediaUris.removeAt(index)
                                        if (index < mediaTypes.size) {
                                            mediaTypes.removeAt(index)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove media",
                                    tint = PureWhite,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            PillPrimaryButton(
                text = when (selectedTab) {
                    0 -> "Publish Alert to Watch"
                    1 -> "Post Help Request"
                    else -> "Publish Help Offer"
                },
                useCoral = selectedTab == 0,
                enabled = title.isNotBlank(),
                onClick = {
                    if (title.isNotBlank()) {
                        val urisList = mediaUris.toList()
                        val typesList = mediaTypes.toList()
                        when (selectedTab) {
                            0 -> onCreateIssue(
                                title.trim(),
                                description.trim(),
                                locationOrSpot.trim().ifBlank { defaultAreaName.ifBlank { "Nearby street block" } },
                                selectedIssueCategory,
                                urisList,
                                typesList
                            )
                            1 -> onCreateNeed(
                                title.trim(),
                                description.trim(),
                                selectedPostCategory,
                                selectedUrgency,
                                selectedExpiryHours,
                                urisList,
                                typesList
                            )
                            else -> onCreateOffer(
                                title.trim(),
                                description.trim(),
                                selectedPostCategory,
                                selectedExpiryHours,
                                urisList,
                                typesList
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("submit_action_button")
            )
        }
    }
}
