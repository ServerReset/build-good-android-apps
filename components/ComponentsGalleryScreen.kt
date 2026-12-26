package com.lordreset.fnb58.ui.screens

import com.lordreset.fnb58.ui.components.Motion
import com.lordreset.fnb58.ui.components.Space

import androidx.compose.foundation.BorderStroke
import kotlinx.coroutines.delay
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.runtime.derivedStateOf
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.scaleIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.AnimatedContent
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.lordreset.fnb58.ui.components.LiquidGlassSurface
import com.lordreset.fnb58.ui.components.DeviceSheet
import com.lordreset.fnb58.data.ScanState
import com.lordreset.fnb58.data.MeterUiState
import com.lordreset.fnb58.data.AppSettings
import com.lordreset.fnb58.data.ThemeMode
import com.lordreset.fnb58.data.FontChoice
import com.lordreset.fnb58.data.DiscoveredDevice
import com.lordreset.fnb58.ui.components.sheenStrength
import com.lordreset.fnb58.ui.components.sheenCentre
import com.lordreset.fnb58.ui.components.rememberTilt
import com.lordreset.fnb58.ui.components.glintStrength
import com.lordreset.fnb58.ui.components.LocalTilt
import com.lordreset.fnb58.ui.components.rememberTouchExplorationEnabled
import com.lordreset.fnb58.ui.components.newCascade
import com.lordreset.fnb58.ui.components.fadeSlideEntrance
import com.lordreset.fnb58.ui.components.cascadeItem
import com.lordreset.fnb58.ui.components.StudioVerticalFloatingBar
import com.lordreset.fnb58.ui.components.StudioTopBar
import com.lordreset.fnb58.ui.components.StudioHorizontalFloatingBar
import com.lordreset.fnb58.ui.components.ShortcutsDialog
import com.lordreset.fnb58.ui.components.LocalCascade
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Animatable
import kotlinx.coroutines.CoroutineScope
import androidx.compose.animation.core.AnimationVector1D
import kotlin.math.sin
import com.lordreset.fnb58.ui.components.rememberTempColor
import com.lordreset.fnb58.ui.components.rememberPressGrowInteraction
import com.lordreset.fnb58.ui.components.rememberAdaptiveState
import com.lordreset.fnb58.ui.components.relativeLabel
import com.lordreset.fnb58.ui.components.legible
import com.lordreset.fnb58.ui.components.bandOf
import com.lordreset.fnb58.ui.components.UpdateBadged
import com.lordreset.fnb58.ui.components.ProgressiveBlur
import com.lordreset.fnb58.ui.components.BlurEdge
import com.lordreset.fnb58.ui.components.PressGrowBox
import com.lordreset.fnb58.ui.components.MetricTile
import com.lordreset.fnb58.ui.components.MeterChartCard
import com.lordreset.fnb58.ui.components.LocalBackdropBand
import com.lordreset.fnb58.ui.components.LayoutMode
import com.lordreset.fnb58.data.Sample
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AppBarColumn
import androidx.compose.material3.AppBarRow
import androidx.compose.material3.MenuGroupShapes
import androidx.compose.material3.MenuItemShapes
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.VerticalFloatingToolbar
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.MediumFloatingActionButton
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.OutlinedIconToggleButton
import androidx.compose.material3.ElevatedAssistChip
import androidx.compose.material3.ElevatedSuggestionChip
import androidx.compose.material3.ElevatedFilterChip
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.ElevatedToggleButton
import androidx.compose.material3.OutlinedToggleButton
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.LeadingIconTab
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.DismissibleNavigationDrawer
import androidx.compose.material3.DismissibleDrawerSheet
import androidx.compose.material3.TextField
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.material3.VerticalDragHandle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.state.ToggleableState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Card
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.SuggestionChip
import com.lordreset.fnb58.ui.components.Art
import com.lordreset.fnb58.ui.components.Timing
import com.lordreset.fnb58.ui.components.PaletteSource
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.MultiChoiceSegmentedButtonRow
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.InputChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.RichTooltip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.toShape
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBar
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scrim
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.FlexibleBottomAppBar
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.CheckableDropdownMenuItem
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.ModalWideNavigationRail
import androidx.compose.material3.rememberSliderState
import androidx.compose.material3.VerticalSlider
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TopSearchBar
import androidx.compose.material3.DockedSearchBar
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.WideNavigationRailState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import com.lordreset.fnb58.ui.components.LocalReduceMotion
import androidx.compose.runtime.remember
import androidx.compose.runtime.Stable
import com.lordreset.fnb58.ui.components.AdaptiveState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lordreset.fnb58.core.R
import com.lordreset.fnb58.ui.components.AnimatedSlider
import com.lordreset.fnb58.ui.components.ExtendedFab
import com.lordreset.fnb58.ui.components.GlassAlertDialog
import com.lordreset.fnb58.ui.components.GlassCardShell
import com.lordreset.fnb58.ui.components.PressGrowthGroup
import com.lordreset.fnb58.ui.components.RevealText
import com.lordreset.fnb58.ui.components.RollingNumber
import com.lordreset.fnb58.ui.components.rememberDisplayedItems
import com.lordreset.fnb58.ui.components.SkeletonBox
import com.lordreset.fnb58.ui.components.IconBadge
import com.lordreset.fnb58.ui.components.EmptyState
import com.lordreset.fnb58.ui.components.ErrorState
import com.lordreset.fnb58.ui.components.SettingsGroup
import com.lordreset.fnb58.ui.components.SettingRow
import com.lordreset.fnb58.ui.components.MessageBubble
import com.lordreset.fnb58.ui.components.StudioTable
import com.lordreset.fnb58.ui.components.TableColumn
import com.lordreset.fnb58.ui.components.StepIndicator
import com.lordreset.fnb58.ui.components.TagEditor
import com.lordreset.fnb58.ui.components.Gauge
import com.lordreset.fnb58.ui.components.Sparkline
import com.lordreset.fnb58.ui.components.InlineNotice
import com.lordreset.fnb58.ui.components.NoticeTone
import com.lordreset.fnb58.ui.components.StatCard
import com.lordreset.fnb58.ui.components.QuantityStepper
import com.lordreset.fnb58.ui.components.PinInput
import com.lordreset.fnb58.ui.components.RatingStars
import com.lordreset.fnb58.ui.components.MediaPlayerBar
import com.lordreset.fnb58.ui.components.OnboardingPage
import com.lordreset.fnb58.ui.components.OnboardingPager
import com.lordreset.fnb58.ui.components.CodeBlock
import com.lordreset.fnb58.ui.components.StudioMap
import com.lordreset.fnb58.ui.components.MapMarker
import com.lordreset.fnb58.ui.components.Timeline
import com.lordreset.fnb58.ui.components.TimelineEntry
import com.lordreset.fnb58.ui.components.CalendarHeatmap
import com.lordreset.fnb58.ui.components.AvatarHeader
import com.lordreset.fnb58.ui.components.DonutChart
import com.lordreset.fnb58.ui.components.BarChart
import com.lordreset.fnb58.ui.components.AvatarStack
import com.lordreset.fnb58.ui.components.FileRow
import com.lordreset.fnb58.ui.components.DetailRows
import com.lordreset.fnb58.ui.components.Breadcrumbs
import com.lordreset.fnb58.ui.components.ChecklistRow
import com.lordreset.fnb58.ui.components.PasswordStrength
import com.lordreset.fnb58.ui.components.ChatInputBar
import com.lordreset.fnb58.ui.components.ExpandableCard
import com.lordreset.fnb58.ui.components.NotificationRow
import com.lordreset.fnb58.ui.components.ProductRow
import com.lordreset.fnb58.ui.components.PollOption
import com.lordreset.fnb58.ui.components.ProfileStats
import com.lordreset.fnb58.ui.components.pollFractions
import com.lordreset.fnb58.ui.components.LiveDot
import com.lordreset.fnb58.ui.components.Waveform
import com.lordreset.fnb58.ui.components.DateNavigator
import com.lordreset.fnb58.ui.components.CommandPalette
import com.lordreset.fnb58.ui.components.PaletteCommand
import com.lordreset.fnb58.ui.components.KeyCapRow
import com.lordreset.fnb58.ui.components.PlanCard
import com.lordreset.fnb58.ui.components.OrderSummary
import com.lordreset.fnb58.ui.components.OrderLine
import com.lordreset.fnb58.ui.components.SignInForm
import com.lordreset.fnb58.ui.components.PermissionCard
import com.lordreset.fnb58.ui.components.NumberPad
import com.lordreset.fnb58.ui.components.ColorSwatchPicker
import com.lordreset.fnb58.ui.components.TimerDisplay
import com.lordreset.fnb58.ui.components.CardCarousel
import com.lordreset.fnb58.ui.components.appendDigit
import com.lordreset.fnb58.ui.components.backspace
import com.lordreset.fnb58.ui.components.HoldToConfirmButton
import com.lordreset.fnb58.ui.components.SuccessCheck
import com.lordreset.fnb58.ui.components.SegmentedProgress
import com.lordreset.fnb58.ui.components.SelectionActionBar
import com.lordreset.fnb58.ui.components.PhotoGrid
import com.lordreset.fnb58.ui.components.CallControls
import com.lordreset.fnb58.ui.components.TicketCard
import com.lordreset.fnb58.ui.components.StickyHeaderList
import com.lordreset.fnb58.ui.components.CollapsiblePanel
import com.lordreset.fnb58.ui.components.VoteRow
import com.lordreset.fnb58.ui.components.ShareRow
import com.lordreset.fnb58.ui.components.CopyableValue
import com.lordreset.fnb58.ui.components.TypingIndicator
import com.lordreset.fnb58.ui.components.LoadingButton
import com.lordreset.fnb58.ui.components.ComparisonTable
import com.lordreset.fnb58.ui.components.ComparisonRow
import com.lordreset.fnb58.ui.components.SectionHeaderWithAction
import com.lordreset.fnb58.ui.components.Reaction
import com.lordreset.fnb58.ui.components.ReactionRow
import com.lordreset.fnb58.ui.components.AvatarWithPresence
import com.lordreset.fnb58.ui.components.SwipeTabs
import com.lordreset.fnb58.ui.components.ProgressDialog
import com.lordreset.fnb58.ui.components.UpdateCard
import com.lordreset.fnb58.ui.components.SearchHighlightText
import com.lordreset.fnb58.ui.components.ChatListRow
import com.lordreset.fnb58.ui.components.ReplyPreview
import com.lordreset.fnb58.ui.components.DownloadRow
import com.lordreset.fnb58.ui.components.SyncState
import com.lordreset.fnb58.ui.components.SyncStatusRow
import com.lordreset.fnb58.ui.components.StoryRow
import com.lordreset.fnb58.ui.components.PillTabs
import com.lordreset.fnb58.ui.components.CollapsingHeroHeader
import com.lordreset.fnb58.ui.components.CountdownChip
import com.lordreset.fnb58.ui.components.LanguageRow
import com.lordreset.fnb58.ui.components.InlineEditRow
import com.lordreset.fnb58.ui.components.PullQuote
import com.lordreset.fnb58.ui.components.CameraViewfinder
import com.lordreset.fnb58.ui.components.AudioMessageBubble
import com.lordreset.fnb58.ui.components.VideoCard
import com.lordreset.fnb58.ui.components.EmojiPicker
import com.lordreset.fnb58.ui.components.Pagination
import com.lordreset.fnb58.ui.components.SearchableSettings
import com.lordreset.fnb58.ui.components.SettingsEntry
import com.lordreset.fnb58.ui.components.ToggleRowGroup
import com.lordreset.fnb58.ui.components.VerticalStepper
import com.lordreset.fnb58.ui.components.TableOfContents
import com.lordreset.fnb58.ui.components.MediaThumbnailStrip
import com.lordreset.fnb58.ui.components.TagCloud
import com.lordreset.fnb58.ui.components.AvatarUpload
import com.lordreset.fnb58.ui.components.BannerCarousel
import com.lordreset.fnb58.ui.components.BannerItem
import com.lordreset.fnb58.ui.components.SearchHistory
import com.lordreset.fnb58.ui.components.SuccessScreen
import com.lordreset.fnb58.ui.components.DiffBlock
import com.lordreset.fnb58.ui.components.DiffLine
import com.lordreset.fnb58.ui.components.DiffKind
import com.lordreset.fnb58.ui.components.RatingSummary
import com.lordreset.fnb58.ui.components.SegmentedRing
import com.lordreset.fnb58.ui.components.WaveDivider
import com.lordreset.fnb58.ui.components.WeekStrip
import com.lordreset.fnb58.ui.components.CalendarMonth
import com.lordreset.fnb58.ui.components.HabitRow
import com.lordreset.fnb58.ui.components.WalletCard
import com.lordreset.fnb58.ui.components.ImagePager
import com.lordreset.fnb58.ui.components.Confetti
import com.lordreset.fnb58.ui.components.Compass
import com.lordreset.fnb58.ui.components.BatteryChip
import com.lordreset.fnb58.ui.components.SignalBars
import com.lordreset.fnb58.ui.components.ConnectionCard
import com.lordreset.fnb58.ui.components.WeatherCard
import com.lordreset.fnb58.ui.components.AlbumTile
import com.lordreset.fnb58.ui.components.AchievementBadge
import com.lordreset.fnb58.ui.components.QuestCard
import com.lordreset.fnb58.ui.components.KanbanColumn
import com.lordreset.fnb58.ui.components.BoardCard
import com.lordreset.fnb58.ui.components.ChatSeparator
import com.lordreset.fnb58.ui.components.EventRow
import com.lordreset.fnb58.ui.components.ProfileCoverHeader
import com.lordreset.fnb58.ui.components.ThemeSwatch
import com.lordreset.fnb58.ui.components.ThemeSwitcher
import com.lordreset.fnb58.ui.components.ActivityRings
import com.lordreset.fnb58.ui.components.ProgressList
import com.lordreset.fnb58.ui.components.ProgressRow
import com.lordreset.fnb58.ui.components.WizardCard
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import com.lordreset.fnb58.ui.components.ReorderableList
import com.lordreset.fnb58.ui.components.moveItem
import com.lordreset.fnb58.ui.components.SignaturePad
import com.lordreset.fnb58.ui.components.MarqueeText
import com.lordreset.fnb58.ui.components.DividerWithLabel
import com.lordreset.fnb58.ui.components.VideoCallGrid
import com.lordreset.fnb58.ui.components.MusicQueue
import com.lordreset.fnb58.ui.components.ZoomableImage
import com.lordreset.fnb58.ui.components.CoachMark
import com.lordreset.fnb58.ui.components.NpsScale
import com.lordreset.fnb58.ui.components.SurveyOptions
import com.lordreset.fnb58.ui.components.SpeedTestCard
import com.lordreset.fnb58.ui.components.SplashView
import com.lordreset.fnb58.ui.components.AdBanner
import com.lordreset.fnb58.ui.components.CreditsChip
import com.lordreset.fnb58.ui.components.SplitPane
import com.lordreset.fnb58.ui.components.TrimBar
import com.lordreset.fnb58.ui.components.TrendCard
import com.lordreset.fnb58.ui.components.RecorderCard
import com.lordreset.fnb58.ui.components.FullPlayerControls
import com.lordreset.fnb58.ui.components.HueSlider
import com.lordreset.fnb58.ui.components.WeatherHourlyStrip
import com.lordreset.fnb58.ui.components.ContrastChecker
import com.lordreset.fnb58.ui.components.UnitConverter
import com.lordreset.fnb58.ui.components.UnitGroup
import com.lordreset.fnb58.ui.components.UnitOption
import com.lordreset.fnb58.ui.components.CurrencyField
import com.lordreset.fnb58.ui.components.PhoneField
import com.lordreset.fnb58.ui.components.PasswordField
import com.lordreset.fnb58.ui.components.SelectionList
import com.lordreset.fnb58.ui.components.BeforeAfterSlider
import com.lordreset.fnb58.ui.components.SortableTable
import com.lordreset.fnb58.ui.components.SortDir
import com.lordreset.fnb58.ui.components.RatingBreakdown
import com.lordreset.fnb58.ui.components.VerticalTimeline
import com.lordreset.fnb58.ui.components.OtpCodeDisplay
import com.lordreset.fnb58.ui.components.InboxItem
import com.lordreset.fnb58.ui.components.sortRows
import com.lordreset.fnb58.ui.components.StopwatchCard
import com.lordreset.fnb58.ui.components.TransferStatsCard
import com.lordreset.fnb58.ui.components.SwatchRow
import com.lordreset.fnb58.ui.components.FaqList
import com.lordreset.fnb58.ui.components.MetricGrid
import com.lordreset.fnb58.ui.components.TagRow
import com.lordreset.fnb58.ui.components.normalizeTags
import com.lordreset.fnb58.ui.components.CreditCardDisplay
import com.lordreset.fnb58.ui.components.Pagination
import com.lordreset.fnb58.ui.components.AvatarGroup
import com.lordreset.fnb58.ui.components.BreadcrumbBar
import com.lordreset.fnb58.ui.components.CountdownCard
import com.lordreset.fnb58.ui.components.SparkBarChart
import com.lordreset.fnb58.ui.components.PasswordStrengthField
import com.lordreset.fnb58.ui.components.PaymentFields
import com.lordreset.fnb58.ui.components.CouponField
import com.lordreset.fnb58.ui.components.NumericStepper
import com.lordreset.fnb58.ui.components.FilterChipGroup
import com.lordreset.fnb58.ui.components.StackedBar
import com.lordreset.fnb58.ui.components.SkeletonList
import com.lordreset.fnb58.ui.components.ReceiptCard
import com.lordreset.fnb58.ui.components.ReceiptLine
import com.lordreset.fnb58.ui.components.QuotaBar
import com.lordreset.fnb58.ui.components.RatingInput
import com.lordreset.fnb58.ui.components.AddressForm
import com.lordreset.fnb58.ui.components.AddressInput
import com.lordreset.fnb58.ui.components.CheckoutSummary
import com.lordreset.fnb58.ui.components.timeAgo
import com.lordreset.fnb58.ui.components.SegmentedGauge
import com.lordreset.fnb58.ui.components.PromoCarousel
import com.lordreset.fnb58.ui.components.MaskedInputs
import com.lordreset.fnb58.ui.components.OrderTracking
import com.lordreset.fnb58.ui.components.TrackStep
import com.lordreset.fnb58.ui.components.SettingsMatrix
import com.lordreset.fnb58.ui.components.buildTrackSteps
import com.lordreset.fnb58.ui.components.InvoiceCard
import com.lordreset.fnb58.ui.components.BandwidthMeter
import com.lordreset.fnb58.ui.components.PriceBadge
import com.lordreset.fnb58.ui.components.MiniWizard
import com.lordreset.fnb58.ui.components.CommentThread
import com.lordreset.fnb58.ui.components.CommentNode
import com.lordreset.fnb58.ui.components.UptimeBars
import com.lordreset.fnb58.ui.components.MacroSummary
import com.lordreset.fnb58.ui.components.MacroSplit
import com.lordreset.fnb58.ui.components.SeatPicker
import com.lordreset.fnb58.ui.components.SeatState
import com.lordreset.fnb58.ui.components.toggleSeat
import com.lordreset.fnb58.ui.components.KanbanSummary
import com.lordreset.fnb58.ui.components.AudioLevelMeter
import com.lordreset.fnb58.ui.components.laneCounts
import com.lordreset.fnb58.ui.components.BmiCard
import com.lordreset.fnb58.ui.components.ShippingEtaCard
import com.lordreset.fnb58.ui.components.PollResults
import com.lordreset.fnb58.ui.components.FeatureFlags
import com.lordreset.fnb58.ui.components.BatteryHealthCard
import com.lordreset.fnb58.ui.components.WifiSignalCard
import com.lordreset.fnb58.ui.components.SerialCard
import com.lordreset.fnb58.ui.components.CsvPreview
import com.lordreset.fnb58.ui.components.TierComparison
import com.lordreset.fnb58.ui.components.Tier
import com.lordreset.fnb58.ui.components.DownloadState
import com.lordreset.fnb58.ui.components.QueueSummaryCard
import com.lordreset.fnb58.ui.components.summarizeQueue
import com.lordreset.fnb58.ui.components.PermissionRationale
import com.lordreset.fnb58.ui.components.ReleaseNoteCard
import com.lordreset.fnb58.ui.components.LogList
import com.lordreset.fnb58.ui.components.filterLogs
import com.lordreset.fnb58.ui.components.RetryCard
import com.lordreset.fnb58.ui.components.ConnectivityBanner
import com.lordreset.fnb58.ui.components.ConnState
import com.lordreset.fnb58.ui.components.LoginValidationCard
import com.lordreset.fnb58.ui.components.VersionBumpRow
import com.lordreset.fnb58.ui.components.TimeSlotRow
import com.lordreset.fnb58.ui.components.MilestoneCard
import com.lordreset.fnb58.ui.components.SeverityBanner
import com.lordreset.fnb58.ui.components.StorageBreakdown
import com.lordreset.fnb58.ui.components.StorageSlice
import com.lordreset.fnb58.ui.components.AgendaCard
import com.lordreset.fnb58.ui.components.EmptyStateCard
import com.lordreset.fnb58.ui.components.RedactionCard
import com.lordreset.fnb58.ui.components.ReadingStatsCard
import com.lordreset.fnb58.ui.components.OpsCard
import com.lordreset.fnb58.ui.components.CycleEtaCard
import com.lordreset.fnb58.ui.components.AgendaList
import com.lordreset.fnb58.ui.components.AgendaEvent
import com.lordreset.fnb58.ui.components.RecentSearches
import com.lordreset.fnb58.ui.components.StatusToneRow
import com.lordreset.fnb58.ui.components.RiskCard
import com.lordreset.fnb58.ui.components.SplitBillCard
import com.lordreset.fnb58.ui.components.PromoCompatCard
import com.lordreset.fnb58.ui.components.WeightedChecklist
import com.lordreset.fnb58.ui.components.WeightedItem
import com.lordreset.fnb58.ui.components.TipCard
import com.lordreset.fnb58.ui.components.PassFailCard
import com.lordreset.fnb58.ui.components.FileKindCard
import com.lordreset.fnb58.ui.components.AvailabilityCard
import com.lordreset.fnb58.ui.components.DistanceCard
import com.lordreset.fnb58.ui.components.LoanCard
import com.lordreset.fnb58.ui.components.SlugCard
import com.lordreset.fnb58.ui.components.StockCard
import com.lordreset.fnb58.ui.components.AgeSpeedCard
import com.lordreset.fnb58.ui.components.RomanCard
import com.lordreset.fnb58.ui.components.TempCard
import com.lordreset.fnb58.ui.components.EllipsisCard
import com.lordreset.fnb58.ui.components.RankStreakCard
import com.lordreset.fnb58.ui.components.IdCard
import com.lordreset.fnb58.ui.components.PaceCard
import com.lordreset.fnb58.ui.components.SavingsCard
import com.lordreset.fnb58.ui.components.HttpStatusCard
import com.lordreset.fnb58.ui.components.FuelCard
import com.lordreset.fnb58.ui.components.DataCapCard
import com.lordreset.fnb58.ui.components.PriorityPresetCard
import com.lordreset.fnb58.ui.components.NameColorCard
import com.lordreset.fnb58.ui.components.ShippingWeightCard
import com.lordreset.fnb58.ui.components.DiscountLadderCard
import com.lordreset.fnb58.ui.components.ReadingFilenameCard
import com.lordreset.fnb58.ui.components.CurveCard
import com.lordreset.fnb58.ui.components.RenewalDiffCard
import com.lordreset.fnb58.ui.components.UrlHeadroomCard
import com.lordreset.fnb58.ui.components.CostPerDayCard
import com.lordreset.fnb58.ui.components.BulkCard
import com.lordreset.fnb58.ui.components.ShelfCard
import com.lordreset.fnb58.ui.components.GymCard
import com.lordreset.fnb58.ui.components.EntropyRsvpCard
import com.lordreset.fnb58.ui.components.UnitEtaCard
import com.lordreset.fnb58.ui.components.LeaseCard
import com.lordreset.fnb58.ui.components.GroceryCard
import com.lordreset.fnb58.ui.components.WaterScoreCard
import com.lordreset.fnb58.ui.components.SizeCard
import com.lordreset.fnb58.ui.components.OccupancyCard
import com.lordreset.fnb58.ui.components.BatteryEtaCard
import com.lordreset.fnb58.ui.components.IsbnCouponCard
import com.lordreset.fnb58.ui.components.TrackingStepCard
import com.lordreset.fnb58.ui.components.HrZoneCard
import com.lordreset.fnb58.ui.components.RoiWpmCard
import com.lordreset.fnb58.ui.components.MimeCard
import com.lordreset.fnb58.ui.components.LtvMajorityCard
import com.lordreset.fnb58.ui.components.OverlapVolumeCard
import com.lordreset.fnb58.ui.components.ReadabilityCard
import com.lordreset.fnb58.ui.components.RateLimitCard
import com.lordreset.fnb58.ui.components.EmailComfortCard
import com.lordreset.fnb58.ui.components.BurnSeatCard
import com.lordreset.fnb58.ui.components.OneRmCard
import com.lordreset.fnb58.ui.components.SubscriptionTagsCard
import com.lordreset.fnb58.ui.components.ChargeWaitCard
import com.lordreset.fnb58.ui.components.GpaInterestCard
import com.lordreset.fnb58.ui.components.UsernameColorCard
import com.lordreset.fnb58.ui.components.CategorySumCard
import com.lordreset.fnb58.ui.components.TextStatsCard
import com.lordreset.fnb58.ui.components.RecipeCarbonCard
import com.lordreset.fnb58.ui.components.TruncateDoseCard
import com.lordreset.fnb58.ui.components.LatencyChunksCard
import com.lordreset.fnb58.ui.components.SolarMilestoneCard
import com.lordreset.fnb58.ui.components.InitialsCard
import com.lordreset.fnb58.ui.components.SubjectStepsCard
import com.lordreset.fnb58.ui.components.ParkingSplitCard
import com.lordreset.fnb58.ui.components.DedupeCard
import com.lordreset.fnb58.ui.components.InfoTag
import com.lordreset.fnb58.ui.components.LocalGlassHazeState
import com.lordreset.fnb58.ui.components.MorphButton
import com.lordreset.fnb58.ui.components.MorphIconButton
import com.lordreset.fnb58.ui.components.PrimaryAction
import com.lordreset.fnb58.ui.components.PrimaryFab
import com.lordreset.fnb58.ui.components.SettingSwitchRow
import com.lordreset.fnb58.ui.components.SliderEnds
import com.lordreset.fnb58.ui.components.StudioTextField
import com.lordreset.fnb58.ui.theme.StudioShape
import com.lordreset.fnb58.ui.theme.TileShape
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.ui.graphics.RectangleShape
import kotlinx.coroutines.launch
import dev.chrisbanes.haze.ExperimentalHazeApi
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.HazeState

/**
 * Component gallery (owner directive 2026-12-15): every standard component
 * the app ships, live and tappable in one scroll. Hidden entry: tap the
 * Settings version line 7 times. Everything here is the real component —
 * no mocks — so overnight polish happens against shipping code.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class, ExperimentalHazeApi::class)
@Composable
fun ComponentsGalleryScreen(onBack: () -> Unit, modifier: Modifier = Modifier, onToast: (String) -> Unit = {}, settings: AppSettings = AppSettings(), onSettingsChange: (AppSettings) -> Unit = {},) = ComponentsGalleryScreenBackend(onBack = onBack, modifier = modifier, onToast = onToast, settings = settings, onSettingsChange = onSettingsChange)

/**
 * One gallery section as a lazy item: keyed by its title so scrolling back
 * keeps its state, and animated in on first composition (which is exactly
 * when it scrolls into view - that is what laziness buys).
 */

/** One segment of the app's FAB: which slice of the component set to show. */
enum class GalleryView(val label: String, val icon: Int) {
    ALL("All", R.drawable.ic_auto_awesome),
    STOCK("Stock", R.drawable.ic_science),
    CUSTOM("Custom", R.drawable.ic_flash_on),
    SETTINGS("Settings", R.drawable.ic_settings),
}

/** What a gallery section demonstrates: a stock material3 component or a first-party one. */
enum class SectionStyle { STOCK, CUSTOM }

/** The first-party set is marked (BLOO) in its titles; everything else demos stock. Pure, tested. */
fun sectionStyle(title: String): SectionStyle =
    if (title.contains("(BLOO")) SectionStyle.CUSTOM else SectionStyle.STOCK

@Composable
private fun GallerySettingsPage(settings: AppSettings, onChange: (AppSettings) -> Unit, adaptive: com.lordreset.fnb58.ui.components.AdaptiveState,) = GallerySettingsPageBackend(settings = settings, onChange = onChange, adaptive = adaptive)

@Composable
private fun GallerySection(title: String, content: @Composable () -> Unit) = GallerySectionBackend(title = title, content = content)

@Composable
private fun ButtonsSection() = ButtonsSectionBackend()

@Composable
private fun ProgressSection() = ProgressSectionBackend()

@Composable
private fun SkeletonLoadingSection() = SkeletonLoadingSectionBackend()

@Composable
private fun TooltipStockSection() = TooltipStockSectionBackend()

@Composable
private fun LoadingIndicatorsExpressiveSection() = LoadingIndicatorsExpressiveSectionBackend()

@Composable
private fun ExpressiveShapesMaterialshapesSection() = ExpressiveShapesMaterialshapesSectionBackend()

@Composable
private fun ColorRolesMaterialYouSection() = ColorRolesMaterialYouSectionBackend()

@Composable
private fun SnackbarStockSection() = SnackbarStockSectionBackend()

@Composable
private fun SwipeToDismissStockSection() = SwipeToDismissStockSectionBackend()

@Composable
private fun IconButtonsStockSection() = IconButtonsStockSectionBackend()

@Composable
private fun BadgesStockSection() = BadgesStockSectionBackend()

@Composable
private fun ButtonsStockSection() = ButtonsStockSectionBackend()

@Composable
private fun DividersStockSection() = DividersStockSectionBackend()

@Composable
private fun ExtendedFabStockSection() = ExtendedFabStockSectionBackend()

@Composable
private fun PressGrowBoxBlooSection() = PressGrowBoxBlooSectionBackend()

@Composable
private fun RelativeTimeUpdateBadgeBlooSection() = RelativeTimeUpdateBadgeBlooSectionBackend()

@Composable
private fun MeterChartBlooSection() = MeterChartBlooSectionBackend()

@Composable
private fun TopBarBlooSection() = TopBarBlooSectionBackend()

@Composable
private fun AccessibilityBlooSection() = AccessibilityBlooSectionBackend()

@Composable
private fun BottomAppBarStockSection() = BottomAppBarStockSectionBackend()

@Composable
private fun FloatingToolbarStockSection() = FloatingToolbarStockSectionBackend()

@Composable
private fun FabSizesStockSection() = FabSizesStockSectionBackend()

@Composable
private fun ChipMatrixStockSection() = ChipMatrixStockSectionBackend()

@Composable
private fun TopAppBarsStockVariantsSection() = TopAppBarsStockVariantsSectionBackend()

@Composable
private fun DrawerVariantsStockSection() = DrawerVariantsStockSectionBackend()

@Composable
private fun TriStateDragHandleStockSection() = TriStateDragHandleStockSectionBackend()

@Composable
private fun SearchBarFamilyStockSection() = SearchBarFamilyStockSectionBackend()

@Composable
private fun LoadingIndicatorsStockSection() = LoadingIndicatorsStockSectionBackend()

@Composable
private fun SecureTextFieldStockSection() = SecureTextFieldStockSectionBackend()

@Composable
private fun VerticalSliderStockSection() = VerticalSliderStockSectionBackend()

@Composable
private fun ModalWideNavigationRailStockSection() = ModalWideNavigationRailStockSectionBackend()

@Composable
private fun BottomSheetScaffoldStockSection() = BottomSheetScaffoldStockSectionBackend()

@Composable
private fun FlexibleBottomAppBarStockSection() = FlexibleBottomAppBarStockSectionBackend()

@Composable
private fun DateRangePickerStockSection() = DateRangePickerStockSectionBackend()

@Composable
private fun SegmentedListItemsStockSection() = SegmentedListItemsStockSectionBackend()

@Composable
private fun ExpandedSearchBarStockSection() = ExpandedSearchBarStockSectionBackend()

@Composable
private fun DataTableBlooSection() = DataTableBlooSectionBackend()

@Composable
private fun WizardStepperBlooSection() = WizardStepperBlooSectionBackend()

@Composable
private fun GaugeSparklineBlooSection() = GaugeSparklineBlooSectionBackend()

@Composable
private fun TimelineBlooSection() = TimelineBlooSectionBackend()

@Composable
private fun CalendarHeatmapBlooSection() = CalendarHeatmapBlooSectionBackend()

@Composable
private fun ChartsBlooSection() = ChartsBlooSectionBackend()

@Composable
private fun ExpandableCardBlooSection() = ExpandableCardBlooSectionBackend()

@Composable
private fun LiveIndicatorsBlooSection() = LiveIndicatorsBlooSectionBackend()

@Composable
private fun TicketSegmentedProgressBlooSection() = TicketSegmentedProgressBlooSectionBackend()

@Composable
private fun ComparisonTableBlooSection() = ComparisonTableBlooSectionBackend()

@Composable
private fun PresenceAvatarsBlooSection() = PresenceAvatarsBlooSectionBackend()

@Composable
private fun SwipeTabsBlooSection() = SwipeTabsBlooSectionBackend()

@Composable
private fun ChatRowsBlooSection() = ChatRowsBlooSectionBackend()

@Composable
private fun PullQuoteBlooSection() = PullQuoteBlooSectionBackend()

@Composable
private fun SearchableSettingsBlooSection() = SearchableSettingsBlooSectionBackend()

@Composable
private fun BannerCarouselBlooSection() = BannerCarouselBlooSectionBackend()

@Composable
private fun DiffBlockBlooSection() = DiffBlockBlooSectionBackend()

@Composable
private fun RatingSummaryRingBlooSection() = RatingSummaryRingBlooSectionBackend()

@Composable
private fun WaveDividerBlooSection() = WaveDividerBlooSectionBackend()

@Composable
private fun ImagePagerBlooSection() = ImagePagerBlooSectionBackend()

@Composable
private fun ConfettiBlooSection() = ConfettiBlooSectionBackend()

@Composable
private fun AchievementsQuestBlooSection() = AchievementsQuestBlooSectionBackend()

@Composable
private fun ChatSeparatorsEventsBlooSection() = ChatSeparatorsEventsBlooSectionBackend()

@Composable
private fun ActivityRingsProgressBlooSection() = ActivityRingsProgressBlooSectionBackend()

@Composable
private fun SurfaceLevelsBlooSection() = SurfaceLevelsBlooSectionBackend()

@Composable
private fun MusicQueueBlooSection() = MusicQueueBlooSectionBackend()

@Composable
private fun ZoomableImageBlooSection() = ZoomableImageBlooSectionBackend()

@Composable
private fun SpeedTestCreditsBlooSection() = SpeedTestCreditsBlooSectionBackend()

@Composable
private fun SplashViewBlooSection() = SplashViewBlooSectionBackend()

@Composable
private fun AdBannerBlooSection() = AdBannerBlooSectionBackend()

@Composable
private fun ContrastCheckerBlooSection() = ContrastCheckerBlooSectionBackend()

@Composable
private fun UnitConverterBlooSection() = UnitConverterBlooSectionBackend()

@Composable
private fun BeforeAfterSliderBlooSection() = BeforeAfterSliderBlooSectionBackend()

@Composable
private fun RatingBreakdownBlooSection() = RatingBreakdownBlooSectionBackend()

@Composable
private fun VerticalTimelineBlooSection() = VerticalTimelineBlooSectionBackend()

@Composable
private fun StopwatchTransferBlooSection() = StopwatchTransferBlooSectionBackend()

@Composable
private fun AvatarsBreadcrumbsBlooSection() = AvatarsBreadcrumbsBlooSectionBackend()

@Composable
private fun CountdownBlooSection() = CountdownBlooSectionBackend()

@Composable
private fun SparkBarsFileRowBlooSection() = SparkBarsFileRowBlooSectionBackend()

@Composable
private fun StackedBarBlooSection() = StackedBarBlooSectionBackend()

@Composable
private fun SkeletonListBlooSection() = SkeletonListBlooSectionBackend()

@Composable
private fun ReceiptBlooSection() = ReceiptBlooSectionBackend()

@Composable
private fun QuotaTimeAgoBlooSection() = QuotaTimeAgoBlooSectionBackend()

@Composable
private fun CheckoutSummaryBlooSection() = CheckoutSummaryBlooSectionBackend()

@Composable
private fun SegmentedGaugeBlooSection() = SegmentedGaugeBlooSectionBackend()

@Composable
private fun PromoCarouselBlooSection() = PromoCarouselBlooSectionBackend()

@Composable
private fun OrderTrackingBlooSection() = OrderTrackingBlooSectionBackend()

@Composable
private fun InvoiceBlooSection() = InvoiceBlooSectionBackend()

@Composable
private fun BandwidthPriceBadgeBlooSection() = BandwidthPriceBadgeBlooSectionBackend()

@Composable
private fun MiniWizardBlooSection() = MiniWizardBlooSectionBackend()

@Composable
private fun CommentThreadBlooSection() = CommentThreadBlooSectionBackend()

@Composable
private fun UptimeBarsBlooSection() = UptimeBarsBlooSectionBackend()

@Composable
private fun MacroSummaryBlooSection() = MacroSummaryBlooSectionBackend()

@Composable
private fun KanbanAudioBlooSection() = KanbanAudioBlooSectionBackend()

@Composable
private fun BmiEtaBlooSection() = BmiEtaBlooSectionBackend()

@Composable
private fun PollResultsBlooSection() = PollResultsBlooSectionBackend()

@Composable
private fun BatteryWiFiBlooSection() = BatteryWiFiBlooSectionBackend()

@Composable
private fun SerialCsvBlooSection() = SerialCsvBlooSectionBackend()

@Composable
private fun TierComparisonBlooSection() = TierComparisonBlooSectionBackend()

@Composable
private fun DownloadsBlooSection() = DownloadsBlooSectionBackend()

@Composable
private fun PermissionSpeedTestBlooSection() = PermissionSpeedTestBlooSectionBackend()

@Composable
private fun ReleaseNotesLogsBlooSection() = ReleaseNotesLogsBlooSectionBackend()

@Composable
private fun RetryConnectivityBlooSection() = RetryConnectivityBlooSectionBackend()

@Composable
private fun ValidationVersionBumpBlooSection() = ValidationVersionBumpBlooSectionBackend()

@Composable
private fun SeverityBannersBlooSection() = SeverityBannersBlooSectionBackend()

@Composable
private fun StorageAgendaBlooSection() = StorageAgendaBlooSectionBackend()

@Composable
private fun CycleEtaBlooSection() = CycleEtaBlooSectionBackend()

@Composable
private fun AgendaBlooSection() = AgendaBlooSectionBackend()

@Composable
private fun RecentStatusTonesBlooSection() = RecentStatusTonesBlooSectionBackend()

@Composable
private fun RiskSplitBlooSection() = RiskSplitBlooSectionBackend()

@Composable
private fun PromoCompatibilityBlooSection() = PromoCompatibilityBlooSectionBackend()

@Composable
private fun WeightedChecklistBlooSection() = WeightedChecklistBlooSectionBackend()

@Composable
private fun TipPassFailBlooSection() = TipPassFailBlooSectionBackend()

@Composable
private fun FilesAvailabilityBlooSection() = FilesAvailabilityBlooSectionBackend()

@Composable
private fun DistanceBlooSection() = DistanceBlooSectionBackend()

@Composable
private fun LoanSlugBlooSection() = LoanSlugBlooSectionBackend()

@Composable
private fun StockAgeSpeedBlooSection() = StockAgeSpeedBlooSectionBackend()

@Composable
private fun RomanTempBlooSection() = RomanTempBlooSectionBackend()

@Composable
private fun IdPaceBlooSection() = IdPaceBlooSectionBackend()

@Composable
private fun SavingsHttpBlooSection() = SavingsHttpBlooSectionBackend()

@Composable
private fun FuelDataCapBlooSection() = FuelDataCapBlooSectionBackend()

@Composable
private fun PriorityNamesBlooSection() = PriorityNamesBlooSectionBackend()

@Composable
private fun ShippingWeightBlooSection() = ShippingWeightBlooSectionBackend()

@Composable
private fun DiscountReadingBlooSection() = DiscountReadingBlooSectionBackend()

@Composable
private fun CurveRenewalBlooSection() = CurveRenewalBlooSectionBackend()

@Composable
private fun UrlHeadroomBlooSection() = UrlHeadroomBlooSectionBackend()

@Composable
private fun CostPerDayBulkBlooSection() = CostPerDayBulkBlooSectionBackend()

@Composable
private fun ShelfProgressBlooSection() = ShelfProgressBlooSectionBackend()

@Composable
private fun GymVolumeBlooSection() = GymVolumeBlooSectionBackend()

@Composable
private fun EntropyRsvpBlooSection() = EntropyRsvpBlooSectionBackend()

@Composable
private fun UnitPriceEtaBlooSection() = UnitPriceEtaBlooSectionBackend()

@Composable
private fun LeaseGroceryBlooSection() = LeaseGroceryBlooSectionBackend()

@Composable
private fun WaterScoreSizeBlooSection() = WaterScoreSizeBlooSectionBackend()

@Composable
private fun OccupancyBatteryEtaBlooSection() = OccupancyBatteryEtaBlooSectionBackend()

@Composable
private fun IsbnCouponTrackingBlooSection() = IsbnCouponTrackingBlooSectionBackend()

@Composable
private fun HrZoneBlooSection() = HrZoneBlooSectionBackend()

@Composable
private fun RoiWpmBlooSection() = RoiWpmBlooSectionBackend()

@Composable
private fun MimeGuessBlooSection() = MimeGuessBlooSectionBackend()

@Composable
private fun LtvBlooSection() = LtvBlooSectionBackend()

@Composable
private fun OverlapVolumeBlooSection() = OverlapVolumeBlooSectionBackend()

@Composable
private fun ReadabilityMajorityBlooSection() = ReadabilityMajorityBlooSectionBackend()

@Composable
private fun RateLimitBlooSection() = RateLimitBlooSectionBackend()

@Composable
private fun EmailComfortBlooSection() = EmailComfortBlooSectionBackend()

@Composable
private fun BurnRateSeatBlooSection() = BurnRateSeatBlooSectionBackend()

@Composable
private fun RmBlooSection() = RmBlooSectionBackend()

@Composable
private fun ChargeWaitlistBlooSection() = ChargeWaitlistBlooSectionBackend()

@Composable
private fun GpaInterestBlooSection() = GpaInterestBlooSectionBackend()

@Composable
private fun UsernameColorBlooSection() = UsernameColorBlooSectionBackend()

@Composable
private fun CategorySumsBlooSection() = CategorySumsBlooSectionBackend()

@Composable
private fun RecipeCarbonBlooSection() = RecipeCarbonBlooSectionBackend()

@Composable
private fun LatencyChunksBlooSection() = LatencyChunksBlooSectionBackend()

@Composable
private fun SolarMilestonesBlooSection() = SolarMilestonesBlooSectionBackend()

@Composable
private fun InitialsBlooSection() = InitialsBlooSectionBackend()

@Composable
private fun SubjectStepsBlooSection() = SubjectStepsBlooSectionBackend()

@Composable
private fun ParkingSplitBlooSection() = ParkingSplitBlooSectionBackend()

@Composable
private fun DedupeNameBlooSection() = DedupeNameBlooSectionBackend()

@Composable
private fun ChipsTagsSection() = ChipsTagsSectionBackend()

@Composable
private fun ShortNavigationBarStockSection() = ShortNavigationBarStockSectionBackend()

@Composable
private fun TagEditorBlooSection() = TagEditorBlooSectionBackend()

@Composable
private fun RatingBlooSection() = RatingBlooSectionBackend()

@Composable
private fun MapPopupBlooSection() = MapPopupBlooSectionBackend()

@Composable
private fun DateNavigatorBlooSection() = DateNavigatorBlooSectionBackend()

@Composable
private fun NumberPadSwatchesBlooSection() = NumberPadSwatchesBlooSectionBackend()

@Composable
private fun LanguageRowsBlooSection() = LanguageRowsBlooSectionBackend()

@Composable
private fun InlineEditBlooSection() = InlineEditBlooSectionBackend()

@Composable
private fun EmojiPickerBlooSection() = EmojiPickerBlooSectionBackend()

@Composable
private fun VerticalStepperContentsBlooSection() = VerticalStepperContentsBlooSectionBackend()

@Composable
private fun WeekStripHabitsBlooSection() = WeekStripHabitsBlooSectionBackend()

@Composable
private fun MonthCalendarBlooSection() = MonthCalendarBlooSectionBackend()

@Composable
private fun CompassBatteryBlooSection() = CompassBatteryBlooSectionBackend()

@Composable
private fun ReorderableListBlooSection() = ReorderableListBlooSectionBackend()

@Composable
private fun SignaturePadBlooSection() = SignaturePadBlooSectionBackend()

@Composable
private fun SurveyBlooSection() = SurveyBlooSectionBackend()

@Composable
private fun TrimBarBlooSection() = TrimBarBlooSectionBackend()

@Composable
private fun HueSliderWeatherStripBlooSection() = HueSliderWeatherStripBlooSectionBackend()

@Composable
private fun FieldsBlooSection() = FieldsBlooSectionBackend()

@Composable
private fun SelectionListBlooSection() = SelectionListBlooSectionBackend()

@Composable
private fun SortableTableBlooSection() = SortableTableBlooSectionBackend()

@Composable
private fun SwatchesSegmentsBlooSection() = SwatchesSegmentsBlooSectionBackend()

@Composable
private fun TagsBlooSection() = TagsBlooSectionBackend()

@Composable
private fun PasswordStrengthBlooSection() = PasswordStrengthBlooSectionBackend()

@Composable
private fun RatingInputBlooSection() = RatingInputBlooSectionBackend()

@Composable
private fun AddressFormBlooSection() = AddressFormBlooSectionBackend()

@Composable
private fun MaskedInputsBlooSection() = MaskedInputsBlooSectionBackend()

@Composable
private fun SettingsMatrixBlooSection() = SettingsMatrixBlooSectionBackend()

@Composable
private fun SeatPickerBlooSection() = SeatPickerBlooSectionBackend()

@Composable
private fun HeatmapFlagsBlooSection() = HeatmapFlagsBlooSectionBackend()

@Composable
private fun TimeSlotsBlooSection() = TimeSlotsBlooSectionBackend()

@Stable
class GalleryState {
    var nps by mutableStateOf<Int?>(null)
    var myReaction by mutableStateOf<String?>(null)
    var glassOn by mutableStateOf(true)
    var fabState by mutableIntStateOf(0)
    var switchA by mutableStateOf(true)
    var switchB by mutableStateOf(false)
    var volts by mutableFloatStateOf(20f)
    var text by mutableStateOf("")
    var seg by mutableIntStateOf(1)
    var splitResult by mutableStateOf("nothing tapped yet")
    var menuOpen by mutableStateOf(false)
    var tabIndex by mutableIntStateOf(0)
    var range by mutableStateOf(10f..30f)
    var showDialog by mutableStateOf(false)
    var showSheet by mutableStateOf(false)
    var checked by mutableStateOf(true)
    var radio by mutableIntStateOf(0)
    var showDate by mutableStateOf(false)
    var showTime by mutableStateOf(false)
    var showDrawer by mutableStateOf(false)
    var fabMenuOpen by mutableStateOf(false)
    var standaloneMenu by mutableStateOf(false)
    var listRows by mutableStateOf(listOf("Charger A", "Charger B", "Charger C", "Charger D"))
    var rollCount by mutableIntStateOf(7)
    var toggleA by mutableStateOf(true)
    var toggleB by mutableStateOf(false)
    var dropdownOpen by mutableStateOf(false)
    var dropdownValue by mutableStateOf("FNB58")
    var showStockDialog by mutableStateOf(false)
    var showBasicDialog by mutableStateOf(false)
    var wideRailIndex by mutableIntStateOf(0)
    var segSingle by mutableIntStateOf(0)
    var segMulti by mutableStateOf(setOf(0))
    var inputSelected by mutableStateOf(false)
    var railIndex by mutableIntStateOf(0)
    var showShortcuts by mutableStateOf(false)
    var barTab by mutableIntStateOf(0)
    var entranceCycle by mutableIntStateOf(0)
    var showDeviceSheet by mutableStateOf(false)
    var quantity by mutableIntStateOf(2)
    var playing by mutableStateOf(false)
    var chatText by mutableStateOf("")
    var passwordText by mutableStateOf("")
    var checks by mutableStateOf(setOf(0))
    var view by mutableStateOf(GalleryView.ALL)
    var styleMenuOpen by mutableStateOf(false)
    var paletteOpen by mutableStateOf(false)
    var timerRunning by mutableStateOf(false)
    var muted by mutableStateOf(false)
    var cameraOn by mutableStateOf(true)
    var checkedIn by mutableStateOf(false)
    var myVote by mutableIntStateOf(1)
    var savingDemo by mutableStateOf(false)
    var showProgress by mutableStateOf(false)
    var pillTab by mutableIntStateOf(0)
    var heroCollapse by mutableFloatStateOf(0f)
    var page by mutableIntStateOf(3)
    var toggleItems by mutableStateOf(listOf("Wifi only" to true, "Auto sync" to false, "Haptics" to true))
    var thumbSel by mutableIntStateOf(0)
    var history by mutableStateOf(listOf("charger 65w", "usb meter"))
    var wizardStep by mutableIntStateOf(0)
    var themeSel by mutableIntStateOf(0)
    var recording by mutableStateOf(false)
    var playing2 by mutableStateOf(false)
    var playerPos by mutableIntStateOf(34)
    var otpCode by mutableStateOf("42")
    var expiry by mutableStateOf("")
    var iban by mutableStateOf("")
    var coupon by mutableStateOf("")
    var qty by mutableIntStateOf(2)
    var filters by mutableStateOf(setOf("USB-C"))
    var milestones by mutableStateOf(listOf("Design" to true, "Build" to true, "Test" to false, "Ship" to false))
}

@Composable
fun rememberGalleryState(): GalleryState = remember { GalleryState() }

@Composable
private fun FabsTapTheFabToCyclePairRecordStopSection(g: GalleryState) = FabsTapTheFabToCyclePairRecordStopSectionBackend(g = g)

@Composable
private fun SwitchesSliderSection(g: GalleryState, modifier: Modifier) = SwitchesSliderSectionBackend(g = g, modifier = modifier)

@Composable
private fun TextFieldSection(g: GalleryState, modifier: Modifier) = TextFieldSectionBackend(g = g, modifier = modifier)

@Composable
private fun SegmentedPressgrowthgroupSection(g: GalleryState) = SegmentedPressgrowthgroupSectionBackend(g = g)

@Composable
private fun SplitButtonMenuSection(g: GalleryState) = SplitButtonMenuSectionBackend(g = g)

@Composable
private fun TabsStockInPageSubNavigationSection(g: GalleryState) = TabsStockInPageSubNavigationSectionBackend(g = g)

@Composable
private fun RangeSliderStockSection(g: GalleryState, modifier: Modifier) = RangeSliderStockSectionBackend(g = g, modifier = modifier)

@Composable
private fun DialogSheetSection(g: GalleryState) = DialogSheetSectionBackend(g = g)

@Composable
private fun SelectionStockCheckboxRadioSection(g: GalleryState) = SelectionStockCheckboxRadioSectionBackend(g = g)

@Composable
private fun ToastAppToaststateSection(g: GalleryState, onToast: (String) -> Unit) = ToastAppToaststateSectionBackend(g = g, onToast = onToast)

@Composable
private fun FabMenuCustomPatternSection(g: GalleryState, onToast: (String) -> Unit) = FabMenuCustomPatternSectionBackend(g = g, onToast = onToast)

@Composable
private fun StandaloneMenuSection(g: GalleryState, onToast: (String) -> Unit) = StandaloneMenuSectionBackend(g = g, onToast = onToast)

@Composable
private fun NavigationDrawerStockSection(g: GalleryState) = NavigationDrawerStockSectionBackend(g = g)

@Composable
private fun ListItemsAnimatedDeleteSection(g: GalleryState, modifier: Modifier) = ListItemsAnimatedDeleteSectionBackend(g = g, modifier = modifier)

@Composable
private fun RollingNumberRevealTextSection(g: GalleryState) = RollingNumberRevealTextSectionBackend(g = g)

@Composable
private fun GlassCardShellSection(g: GalleryState, modifier: Modifier) = GlassCardShellSectionBackend(g = g, modifier = modifier)

@Composable
private fun AppBarsStockSection(g: GalleryState) = AppBarsStockSectionBackend(g = g)

@Composable
private fun SearchBarStockSection(g: GalleryState, modifier: Modifier) = SearchBarStockSectionBackend(g = g, modifier = modifier)

@Composable
private fun ToggleButtonGroupExpressiveSection(g: GalleryState) = ToggleButtonGroupExpressiveSectionBackend(g = g)

@Composable
private fun ExposedDropdownStockSection(g: GalleryState, modifier: Modifier) = ExposedDropdownStockSectionBackend(g = g, modifier = modifier)

@Composable
private fun DialogVariantsStockSection(g: GalleryState) = DialogVariantsStockSectionBackend(g = g)

@Composable
private fun RichTooltipStockSection(g: GalleryState) = RichTooltipStockSectionBackend(g = g)

@Composable
private fun SegmentedButtonsStockSection(g: GalleryState) = SegmentedButtonsStockSectionBackend(g = g)

@Composable
private fun ChipsStockMoreSection(g: GalleryState, modifier: Modifier) = ChipsStockMoreSectionBackend(g = g, modifier = modifier)

@Composable
private fun ProgressStockSection(g: GalleryState, modifier: Modifier) = ProgressStockSectionBackend(g = g, modifier = modifier)

@Composable
private fun NavigationRailStockSection(g: GalleryState, modifier: Modifier) = NavigationRailStockSectionBackend(g = g, modifier = modifier)

@Composable
private fun CardsStockSection(g: GalleryState, modifier: Modifier) = CardsStockSectionBackend(g = g, modifier = modifier)

@Composable
private fun BasicAlertDialogStockSection(g: GalleryState) = BasicAlertDialogStockSectionBackend(g = g)

@Composable
private fun LegibleTextOnGlassBlooSection(g: GalleryState, modifier: Modifier) = LegibleTextOnGlassBlooSectionBackend(g = g, modifier = modifier)

@Composable
private fun KeyboardShortcutsBlooSection(g: GalleryState) = KeyboardShortcutsBlooSectionBackend(g = g)

@Composable
private fun MotionEntranceBlooSection(g: GalleryState, modifier: Modifier) = MotionEntranceBlooSectionBackend(g = g, modifier = modifier)

@Composable
private fun TiltBlooSection(g: GalleryState, modifier: Modifier) = TiltBlooSectionBackend(g = g, modifier = modifier)

@Composable
private fun ToastsPileBlooSection(g: GalleryState, onToast: (String) -> Unit) = ToastsPileBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun DeviceSheetBlooSection(g: GalleryState) = DeviceSheetBlooSectionBackend(g = g)

@Composable
private fun LiquidGlassSurfaceBlooSection(g: GalleryState, modifier: Modifier) = LiquidGlassSurfaceBlooSectionBackend(g = g, modifier = modifier)

@Composable
private fun IconButtonMatrixStockSection(g: GalleryState) = IconButtonMatrixStockSectionBackend(g = g)

@Composable
private fun ToggleButtonsStockSection(g: GalleryState) = ToggleButtonsStockSectionBackend(g = g)

@Composable
private fun TabsStockVariantsSection(g: GalleryState) = TabsStockVariantsSectionBackend(g = g)

@Composable
private fun TextFieldsStockSection(g: GalleryState, modifier: Modifier) = TextFieldsStockSectionBackend(g = g, modifier = modifier)

@Composable
private fun MenuItemVariantsStockSection(g: GalleryState) = MenuItemVariantsStockSectionBackend(g = g)

@Composable
private fun ScrollableTabRowsStockSection(g: GalleryState) = ScrollableTabRowsStockSectionBackend(g = g)

@Composable
private fun FabMenuToggleStockExpressiveSection(g: GalleryState) = FabMenuToggleStockExpressiveSectionBackend(g = g)

@Composable
private fun ScrimStockSection(g: GalleryState, modifier: Modifier) = ScrimStockSectionBackend(g = g, modifier = modifier)

@Composable
private fun AppBarRowColumnExpressiveSection(g: GalleryState) = AppBarRowColumnExpressiveSectionBackend(g = g)

@Composable
private fun EmptyErrorStatesBlooSection(g: GalleryState, onToast: (String) -> Unit) = EmptyErrorStatesBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun SettingsGroupBlooSection(g: GalleryState, onToast: (String) -> Unit) = SettingsGroupBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun ChatBubblesBlooSection(g: GalleryState) = ChatBubblesBlooSectionBackend(g = g)

@Composable
private fun NoticesBlooSection(g: GalleryState, onToast: (String) -> Unit) = NoticesBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun StatCardsBlooSection(g: GalleryState, modifier: Modifier) = StatCardsBlooSectionBackend(g = g, modifier = modifier)

@Composable
private fun QuantityStepperBlooSection(g: GalleryState) = QuantityStepperBlooSectionBackend(g = g)

@Composable
private fun PinInputBlooSection(g: GalleryState, onToast: (String) -> Unit) = PinInputBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun MediaPlayerBlooSection(g: GalleryState) = MediaPlayerBlooSectionBackend(g = g)

@Composable
private fun OnboardingPagerBlooSection(g: GalleryState, onToast: (String) -> Unit) = OnboardingPagerBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun CodeBlockBlooSection(g: GalleryState, onToast: (String) -> Unit) = CodeBlockBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun AvatarHeaderBlooSection(g: GalleryState, onToast: (String) -> Unit) = AvatarHeaderBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun AvatarStackFileRowBlooSection(g: GalleryState, onToast: (String) -> Unit) = AvatarStackFileRowBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun DetailRowsBreadcrumbsBlooSection(g: GalleryState, onToast: (String) -> Unit) = DetailRowsBreadcrumbsBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun ChecklistBlooSection(g: GalleryState) = ChecklistBlooSectionBackend(g = g)

@Composable
private fun PasswordChatInputBlooSection(g: GalleryState, onToast: (String) -> Unit) = PasswordChatInputBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun FeedRowsBlooSection(g: GalleryState, onToast: (String) -> Unit) = FeedRowsBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun PollBlooSection(g: GalleryState, onToast: (String) -> Unit) = PollBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun CommandPaletteBlooSection(g: GalleryState) = CommandPaletteBlooSectionBackend(g = g)

@Composable
private fun PlansOrderBlooSection(g: GalleryState, modifier: Modifier, onToast: (String) -> Unit) = PlansOrderBlooSectionBackend(g = g, modifier = modifier, onToast = onToast)

@Composable
private fun SignInPermissionBlooSection(g: GalleryState, onToast: (String) -> Unit) = SignInPermissionBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun TimerCarouselBlooSection(g: GalleryState, modifier: Modifier) = TimerCarouselBlooSectionBackend(g = g, modifier = modifier)

@Composable
private fun HoldToConfirmSuccessBlooSection(g: GalleryState, onToast: (String) -> Unit) = HoldToConfirmSuccessBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun SelectionBarPhotoGridBlooSection(g: GalleryState, onToast: (String) -> Unit) = SelectionBarPhotoGridBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun CallControlsBlooSection(g: GalleryState, onToast: (String) -> Unit) = CallControlsBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun StickyHeadersCollapsingPanelBlooSection(g: GalleryState, onToast: (String) -> Unit) = StickyHeadersCollapsingPanelBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun VoteShareBlooSection(g: GalleryState, onToast: (String) -> Unit) = VoteShareBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun CopyableTypingLoadingBlooSection(g: GalleryState, onToast: (String) -> Unit) = CopyableTypingLoadingBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun ProgressDialogUpdateBlooSection(g: GalleryState, onToast: (String) -> Unit) = ProgressDialogUpdateBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun SearchHighlightBlooSection(g: GalleryState) = SearchHighlightBlooSectionBackend(g = g)

@Composable
private fun TransfersBlooSection(g: GalleryState, onToast: (String) -> Unit) = TransfersBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun StoriesPillTabsBlooSection(g: GalleryState, onToast: (String) -> Unit) = StoriesPillTabsBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun CollapsingHeroCountdownBlooSection(g: GalleryState) = CollapsingHeroCountdownBlooSectionBackend(g = g)

@Composable
private fun CameraViewfinderBlooSection(g: GalleryState, onToast: (String) -> Unit) = CameraViewfinderBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun MediaAudioVideoBlooSection(g: GalleryState, onToast: (String) -> Unit) = MediaAudioVideoBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun PaginationBlooSection(g: GalleryState) = PaginationBlooSectionBackend(g = g)

@Composable
private fun ToggleGroupBlooSection(g: GalleryState) = ToggleGroupBlooSectionBackend(g = g)

@Composable
private fun ThumbnailsTagCloudAvatarBlooSection(g: GalleryState, onToast: (String) -> Unit) = ThumbnailsTagCloudAvatarBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun SearchHistoryBlooSection(g: GalleryState, onToast: (String) -> Unit) = SearchHistoryBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun SuccessScreenBlooSection(g: GalleryState, onToast: (String) -> Unit) = SuccessScreenBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun WalletCardBlooSection(g: GalleryState) = WalletCardBlooSectionBackend(g = g)

@Composable
private fun ConnectionCardBlooSection(g: GalleryState, onToast: (String) -> Unit) = ConnectionCardBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun WeatherAlbumBlooSection(g: GalleryState, modifier: Modifier, onToast: (String) -> Unit) = WeatherAlbumBlooSectionBackend(g = g, modifier = modifier, onToast = onToast)

@Composable
private fun KanbanBoardBlooSection(g: GalleryState, onToast: (String) -> Unit) = KanbanBoardBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun ProfileCoverThemesBlooSection(g: GalleryState, onToast: (String) -> Unit) = ProfileCoverThemesBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun WizardCardBlooSection(g: GalleryState, onToast: (String) -> Unit) = WizardCardBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun TypographySpecimenBlooSection(g: GalleryState) = TypographySpecimenBlooSectionBackend(g = g)

@Composable
private fun IconGridBlooSection(g: GalleryState, modifier: Modifier) = IconGridBlooSectionBackend(g = g, modifier = modifier)

@Composable
private fun MarqueeDividerBlooSection(g: GalleryState) = MarqueeDividerBlooSectionBackend(g = g)

@Composable
private fun CallGridBlooSection(g: GalleryState) = CallGridBlooSectionBackend(g = g)

@Composable
private fun SplitPaneBlooSection(g: GalleryState, modifier: Modifier) = SplitPaneBlooSectionBackend(g = g, modifier = modifier)

@Composable
private fun TrendRecorderBlooSection(g: GalleryState) = TrendRecorderBlooSectionBackend(g = g)

@Composable
private fun PlayerBlooSection(g: GalleryState) = PlayerBlooSectionBackend(g = g)

@Composable
private fun OtpInboxBlooSection(g: GalleryState, modifier: Modifier) = OtpInboxBlooSectionBackend(g = g, modifier = modifier)

@Composable
private fun FaqMetricsBlooSection(g: GalleryState) = FaqMetricsBlooSectionBackend(g = g)

@Composable
private fun CreditCardBlooSection(g: GalleryState) = CreditCardBlooSectionBackend(g = g)

@Composable
private fun PaginationPageNumbersBlooSection(g: GalleryState) = PaginationPageNumbersBlooSectionBackend(g = g)

@Composable
private fun PaymentFieldsBlooSection(g: GalleryState) = PaymentFieldsBlooSectionBackend(g = g)

@Composable
private fun CouponBlooSection(g: GalleryState) = CouponBlooSectionBackend(g = g)

@Composable
private fun NumericStepperBlooSection(g: GalleryState) = NumericStepperBlooSectionBackend(g = g)

@Composable
private fun FilterChipsBlooSection(g: GalleryState) = FilterChipsBlooSectionBackend(g = g)

@Composable
private fun MilestonesBlooSection(g: GalleryState) = MilestonesBlooSectionBackend(g = g)

@Composable
private fun EmptyStateBlooSection(g: GalleryState) = EmptyStateBlooSectionBackend(g = g)

@Composable
private fun RedactionReadingBlooSection(g: GalleryState) = RedactionReadingBlooSectionBackend(g = g)

@Composable
private fun OpsSummaryBlooSection(g: GalleryState) = OpsSummaryBlooSectionBackend(g = g)

@Composable
private fun EllipsisRankBlooSection(g: GalleryState) = EllipsisRankBlooSectionBackend(g = g)

@Composable
private fun SubscriptionTagsBlooSection(g: GalleryState) = SubscriptionTagsBlooSectionBackend(g = g)

@Composable
private fun TextStatsBlooSection(g: GalleryState) = TextStatsBlooSectionBackend(g = g)

@Composable
private fun TruncateDoseBlooSection(g: GalleryState) = TruncateDoseBlooSectionBackend(g = g)

@Composable
private fun FabsTapTheFabToCyclePairRecordStopSection2(g: GalleryState) = FabsTapTheFabToCyclePairRecordStopSection2Backend(g = g)

@Composable
private fun SwitchesSliderSection2(g: GalleryState, modifier: Modifier) = SwitchesSliderSection2Backend(g = g, modifier = modifier)

@Composable
private fun TextFieldSection2(g: GalleryState, modifier: Modifier) = TextFieldSection2Backend(g = g, modifier = modifier)

@Composable
private fun SegmentedPressgrowthgroupSection2(g: GalleryState) = SegmentedPressgrowthgroupSection2Backend(g = g)

@Composable
private fun SplitButtonMenuSection2(g: GalleryState) = SplitButtonMenuSection2Backend(g = g)

@Composable
private fun TabsStockInPageSubNavigationSection2(g: GalleryState) = TabsStockInPageSubNavigationSection2Backend(g = g)

@Composable
private fun RangeSliderStockSection2(g: GalleryState, modifier: Modifier) = RangeSliderStockSection2Backend(g = g, modifier = modifier)

@Composable
private fun DialogSheetSection2(g: GalleryState) = DialogSheetSection2Backend(g = g)

@Composable
private fun SelectionStockCheckboxRadioSection2(g: GalleryState) = SelectionStockCheckboxRadioSection2Backend(g = g)

@Composable
private fun PickersStockDateTimeSection(g: GalleryState, dateState: DatePickerState, timeState: TimePickerState) = PickersStockDateTimeSectionBackend(g = g, dateState = dateState, timeState = timeState)

@Composable
private fun ToastAppToaststateSection2(g: GalleryState, onToast: (String) -> Unit) = ToastAppToaststateSection2Backend(g = g, onToast = onToast)

@Composable
private fun FabMenuCustomPatternSection2(g: GalleryState, onToast: (String) -> Unit) = FabMenuCustomPatternSection2Backend(g = g, onToast = onToast)

@Composable
private fun StandaloneMenuSection2(g: GalleryState, onToast: (String) -> Unit) = StandaloneMenuSection2Backend(g = g, onToast = onToast)

@Composable
private fun NavigationDrawerStockSection2(g: GalleryState) = NavigationDrawerStockSection2Backend(g = g)

@Composable
private fun ListItemsAnimatedDeleteSection2(g: GalleryState, modifier: Modifier) = ListItemsAnimatedDeleteSection2Backend(g = g, modifier = modifier)

@Composable
private fun RollingNumberRevealTextSection2(g: GalleryState) = RollingNumberRevealTextSection2Backend(g = g)

@Composable
private fun GlassCardShellSection2(g: GalleryState, modifier: Modifier) = GlassCardShellSection2Backend(g = g, modifier = modifier)

@Composable
private fun AppBarsStockSection2(g: GalleryState) = AppBarsStockSection2Backend(g = g)

@Composable
private fun SearchBarStockSection2(g: GalleryState, modifier: Modifier) = SearchBarStockSection2Backend(g = g, modifier = modifier)

@Composable
private fun ToggleButtonGroupExpressiveSection2(g: GalleryState) = ToggleButtonGroupExpressiveSection2Backend(g = g)

@Composable
private fun ExposedDropdownStockSection2(g: GalleryState, modifier: Modifier) = ExposedDropdownStockSection2Backend(g = g, modifier = modifier)

@Composable
private fun DialogVariantsStockSection2(g: GalleryState) = DialogVariantsStockSection2Backend(g = g)

@Composable
private fun RichTooltipStockSection2(g: GalleryState) = RichTooltipStockSection2Backend(g = g)

@Composable
private fun SegmentedButtonsStockSection2(g: GalleryState) = SegmentedButtonsStockSection2Backend(g = g)

@Composable
private fun ChipsStockMoreSection2(g: GalleryState, modifier: Modifier) = ChipsStockMoreSection2Backend(g = g, modifier = modifier)

@Composable
private fun ProgressStockSection2(g: GalleryState, modifier: Modifier) = ProgressStockSection2Backend(g = g, modifier = modifier)

@Composable
private fun NavigationRailStockSection2(g: GalleryState, modifier: Modifier) = NavigationRailStockSection2Backend(g = g, modifier = modifier)

@Composable
private fun CardsStockSection2(g: GalleryState, modifier: Modifier) = CardsStockSection2Backend(g = g, modifier = modifier)

@Composable
private fun WideNavigationRailStockSection(g: GalleryState, modifier: Modifier, wideRailState: WideNavigationRailState) = WideNavigationRailStockSectionBackend(g = g, modifier = modifier, wideRailState = wideRailState)

@Composable
private fun BasicAlertDialogStockSection2(g: GalleryState) = BasicAlertDialogStockSection2Backend(g = g)

@Composable
private fun LegibleTextOnGlassBlooSection2(g: GalleryState, modifier: Modifier) = LegibleTextOnGlassBlooSection2Backend(g = g, modifier = modifier)

@Composable
private fun KeyboardShortcutsBlooSection2(g: GalleryState) = KeyboardShortcutsBlooSection2Backend(g = g)

@Composable
private fun MotionEntranceBlooSection2(g: GalleryState, modifier: Modifier) = MotionEntranceBlooSection2Backend(g = g, modifier = modifier)

@Composable
private fun TiltBlooSection2(g: GalleryState, modifier: Modifier) = TiltBlooSection2Backend(g = g, modifier = modifier)

@Composable
private fun ToastsPileBlooSection2(g: GalleryState, onToast: (String) -> Unit) = ToastsPileBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun DeviceSheetBlooSection2(g: GalleryState) = DeviceSheetBlooSection2Backend(g = g)

@Composable
private fun LiquidGlassSurfaceBlooSection2(g: GalleryState, modifier: Modifier) = LiquidGlassSurfaceBlooSection2Backend(g = g, modifier = modifier)

@Composable
private fun IconButtonMatrixStockSection2(g: GalleryState) = IconButtonMatrixStockSection2Backend(g = g)

@Composable
private fun ToggleButtonsStockSection2(g: GalleryState) = ToggleButtonsStockSection2Backend(g = g)

@Composable
private fun TabsStockVariantsSection2(g: GalleryState) = TabsStockVariantsSection2Backend(g = g)

@Composable
private fun TextFieldsStockSection2(g: GalleryState, modifier: Modifier) = TextFieldsStockSection2Backend(g = g, modifier = modifier)

@Composable
private fun MenuItemVariantsStockSection2(g: GalleryState) = MenuItemVariantsStockSection2Backend(g = g)

@Composable
private fun ScrollableTabRowsStockSection2(g: GalleryState) = ScrollableTabRowsStockSection2Backend(g = g)

@Composable
private fun FabMenuToggleStockExpressiveSection2(g: GalleryState) = FabMenuToggleStockExpressiveSection2Backend(g = g)

@Composable
private fun ScrimStockSection2(g: GalleryState, modifier: Modifier) = ScrimStockSection2Backend(g = g, modifier = modifier)

@Composable
private fun AppBarRowColumnExpressiveSection2(g: GalleryState) = AppBarRowColumnExpressiveSection2Backend(g = g)

@Composable
private fun EmptyErrorStatesBlooSection2(g: GalleryState, onToast: (String) -> Unit) = EmptyErrorStatesBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun SettingsGroupBlooSection2(g: GalleryState, onToast: (String) -> Unit) = SettingsGroupBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun ChatBubblesBlooSection2(g: GalleryState) = ChatBubblesBlooSection2Backend(g = g)

@Composable
private fun NoticesBlooSection2(g: GalleryState, onToast: (String) -> Unit) = NoticesBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun StatCardsBlooSection2(g: GalleryState, modifier: Modifier) = StatCardsBlooSection2Backend(g = g, modifier = modifier)

@Composable
private fun QuantityStepperBlooSection2(g: GalleryState) = QuantityStepperBlooSection2Backend(g = g)

@Composable
private fun PinInputBlooSection2(g: GalleryState, onToast: (String) -> Unit) = PinInputBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun MediaPlayerBlooSection2(g: GalleryState) = MediaPlayerBlooSection2Backend(g = g)

@Composable
private fun OnboardingPagerBlooSection2(g: GalleryState, onToast: (String) -> Unit) = OnboardingPagerBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun CodeBlockBlooSection2(g: GalleryState, onToast: (String) -> Unit) = CodeBlockBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun AvatarHeaderBlooSection2(g: GalleryState, onToast: (String) -> Unit) = AvatarHeaderBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun AvatarStackFileRowBlooSection2(g: GalleryState, onToast: (String) -> Unit) = AvatarStackFileRowBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun DetailRowsBreadcrumbsBlooSection2(g: GalleryState, onToast: (String) -> Unit) = DetailRowsBreadcrumbsBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun ChecklistBlooSection2(g: GalleryState) = ChecklistBlooSection2Backend(g = g)

@Composable
private fun PasswordChatInputBlooSection2(g: GalleryState, onToast: (String) -> Unit) = PasswordChatInputBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun FeedRowsBlooSection2(g: GalleryState, onToast: (String) -> Unit) = FeedRowsBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun PollBlooSection2(g: GalleryState, onToast: (String) -> Unit) = PollBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun CommandPaletteBlooSection2(g: GalleryState) = CommandPaletteBlooSection2Backend(g = g)

@Composable
private fun PlansOrderBlooSection2(g: GalleryState, modifier: Modifier, onToast: (String) -> Unit) = PlansOrderBlooSection2Backend(g = g, modifier = modifier, onToast = onToast)

@Composable
private fun SignInPermissionBlooSection2(g: GalleryState, onToast: (String) -> Unit) = SignInPermissionBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun TimerCarouselBlooSection2(g: GalleryState, modifier: Modifier) = TimerCarouselBlooSection2Backend(g = g, modifier = modifier)

@Composable
private fun HoldToConfirmSuccessBlooSection2(g: GalleryState, onToast: (String) -> Unit) = HoldToConfirmSuccessBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun SelectionBarPhotoGridBlooSection2(g: GalleryState, onToast: (String) -> Unit) = SelectionBarPhotoGridBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun CallControlsBlooSection2(g: GalleryState, onToast: (String) -> Unit) = CallControlsBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun StickyHeadersCollapsingPanelBlooSection2(g: GalleryState, onToast: (String) -> Unit) = StickyHeadersCollapsingPanelBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun VoteShareBlooSection2(g: GalleryState, onToast: (String) -> Unit) = VoteShareBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun CopyableTypingLoadingBlooSection2(g: GalleryState, onToast: (String) -> Unit) = CopyableTypingLoadingBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun ProgressDialogUpdateBlooSection2(g: GalleryState, onToast: (String) -> Unit) = ProgressDialogUpdateBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun SearchHighlightBlooSection2(g: GalleryState) = SearchHighlightBlooSection2Backend(g = g)

@Composable
private fun TransfersBlooSection2(g: GalleryState, onToast: (String) -> Unit) = TransfersBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun StoriesPillTabsBlooSection2(g: GalleryState, onToast: (String) -> Unit) = StoriesPillTabsBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun CollapsingHeroCountdownBlooSection2(g: GalleryState) = CollapsingHeroCountdownBlooSection2Backend(g = g)

@Composable
private fun CameraViewfinderBlooSection2(g: GalleryState, onToast: (String) -> Unit) = CameraViewfinderBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun MediaAudioVideoBlooSection2(g: GalleryState, onToast: (String) -> Unit) = MediaAudioVideoBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun PaginationBlooSection2(g: GalleryState) = PaginationBlooSection2Backend(g = g)

@Composable
private fun ToggleGroupBlooSection2(g: GalleryState) = ToggleGroupBlooSection2Backend(g = g)

@Composable
private fun ThumbnailsTagCloudAvatarBlooSection2(g: GalleryState, onToast: (String) -> Unit) = ThumbnailsTagCloudAvatarBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun SearchHistoryBlooSection2(g: GalleryState, onToast: (String) -> Unit) = SearchHistoryBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun SuccessScreenBlooSection2(g: GalleryState, onToast: (String) -> Unit) = SuccessScreenBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun WalletCardBlooSection2(g: GalleryState) = WalletCardBlooSection2Backend(g = g)

@Composable
private fun ConnectionCardBlooSection2(g: GalleryState, onToast: (String) -> Unit) = ConnectionCardBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun WeatherAlbumBlooSection2(g: GalleryState, modifier: Modifier, onToast: (String) -> Unit) = WeatherAlbumBlooSection2Backend(g = g, modifier = modifier, onToast = onToast)

@Composable
private fun KanbanBoardBlooSection2(g: GalleryState, onToast: (String) -> Unit) = KanbanBoardBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun ProfileCoverThemesBlooSection2(g: GalleryState, onToast: (String) -> Unit) = ProfileCoverThemesBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun WizardCardBlooSection2(g: GalleryState, onToast: (String) -> Unit) = WizardCardBlooSection2Backend(g = g, onToast = onToast)

@Composable
private fun TypographySpecimenBlooSection2(g: GalleryState) = TypographySpecimenBlooSection2Backend(g = g)

@Composable
private fun IconGridBlooSection2(g: GalleryState, modifier: Modifier) = IconGridBlooSection2Backend(g = g, modifier = modifier)

@Composable
private fun MarqueeDividerBlooSection2(g: GalleryState) = MarqueeDividerBlooSection2Backend(g = g)

@Composable
private fun CallGridBlooSection2(g: GalleryState) = CallGridBlooSection2Backend(g = g)

@Composable
private fun SplitPaneBlooSection2(g: GalleryState, modifier: Modifier) = SplitPaneBlooSection2Backend(g = g, modifier = modifier)

@Composable
private fun TrendRecorderBlooSection2(g: GalleryState) = TrendRecorderBlooSection2Backend(g = g)

@Composable
private fun PlayerBlooSection2(g: GalleryState) = PlayerBlooSection2Backend(g = g)

@Composable
private fun OtpInboxBlooSection2(g: GalleryState, modifier: Modifier) = OtpInboxBlooSection2Backend(g = g, modifier = modifier)

@Composable
private fun FaqMetricsBlooSection2(g: GalleryState) = FaqMetricsBlooSection2Backend(g = g)

@Composable
private fun CreditCardBlooSection2(g: GalleryState) = CreditCardBlooSection2Backend(g = g)

@Composable
private fun PaginationPageNumbersBlooSection2(g: GalleryState) = PaginationPageNumbersBlooSection2Backend(g = g)

@Composable
private fun PaymentFieldsBlooSection2(g: GalleryState) = PaymentFieldsBlooSection2Backend(g = g)

@Composable
private fun CouponBlooSection2(g: GalleryState) = CouponBlooSection2Backend(g = g)

@Composable
private fun NumericStepperBlooSection2(g: GalleryState) = NumericStepperBlooSection2Backend(g = g)

@Composable
private fun FilterChipsBlooSection2(g: GalleryState) = FilterChipsBlooSection2Backend(g = g)

@Composable
private fun MilestonesBlooSection2(g: GalleryState) = MilestonesBlooSection2Backend(g = g)

@Composable
private fun EmptyStateBlooSection2(g: GalleryState) = EmptyStateBlooSection2Backend(g = g)

@Composable
private fun RedactionReadingBlooSection2(g: GalleryState) = RedactionReadingBlooSection2Backend(g = g)

@Composable
private fun OpsSummaryBlooSection2(g: GalleryState) = OpsSummaryBlooSection2Backend(g = g)

@Composable
private fun EllipsisRankBlooSection2(g: GalleryState) = EllipsisRankBlooSection2Backend(g = g)

@Composable
private fun SubscriptionTagsBlooSection2(g: GalleryState) = SubscriptionTagsBlooSection2Backend(g = g)

@Composable
private fun TextStatsBlooSection2(g: GalleryState) = TextStatsBlooSection2Backend(g = g)

@Composable
private fun TruncateDoseBlooSection2(g: GalleryState) = TruncateDoseBlooSection2Backend(g = g)

@Composable
private fun AdaptiveLayoutBlooSection(g: GalleryState, modifier: Modifier, adaptive: AdaptiveState) = AdaptiveLayoutBlooSectionBackend(g = g, modifier = modifier, adaptive = adaptive)

@Composable
private fun MetricTilesBlooSection(g: GalleryState, modifier: Modifier, adaptive: AdaptiveState) = MetricTilesBlooSectionBackend(g = g, modifier = modifier, adaptive = adaptive)

@Composable
private fun FloatingBarBlooSection(g: GalleryState, modifier: Modifier, adaptive: AdaptiveState) = FloatingBarBlooSectionBackend(g = g, modifier = modifier, adaptive = adaptive)

@Composable
private fun CascadeBlooSection(g: GalleryState, modifier: Modifier, cascadeProgress: Animatable<Float, AnimationVector1D>, cascadeScope: CoroutineScope) = CascadeBlooSectionBackend(g = g, modifier = modifier, cascadeProgress = cascadeProgress, cascadeScope = cascadeScope)

@Composable
private fun SectionHeaderReactionsBlooSection(g: GalleryState, onToast: (String) -> Unit) = SectionHeaderReactionsBlooSectionBackend(g = g, onToast = onToast)

@Composable
private fun CoachMarkNpsBlooSection(g: GalleryState, onToast: (String) -> Unit) = CoachMarkNpsBlooSectionBackend(g = g, onToast = onToast)

// Backends: the bodies behind the one-line presets above.

@Composable
fun ComponentsGalleryScreenBackend(onBack: () -> Unit, modifier: Modifier, onToast: (String) -> Unit, settings: AppSettings, onSettingsChange: (AppSettings) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val g = rememberGalleryState()
    val hazeState = LocalGlassHazeState.current
    var glassOn by g::glassOn
    var fabState by g::fabState
    var switchA by g::switchA
    var switchB by g::switchB
    var volts by g::volts
    var text by g::text
    var seg by g::seg
    var splitResult by g::splitResult
    var menuOpen by g::menuOpen
    var tabIndex by g::tabIndex
    var range by g::range
    var showDialog by g::showDialog
    var showSheet by g::showSheet
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var checked by g::checked
    var radio by g::radio
    var showDate by g::showDate
    var showTime by g::showTime
    val dateState = rememberDatePickerState()
    val timeState = rememberTimePickerState(initialHour = 9, initialMinute = 30, is24Hour = false)
    var showDrawer by g::showDrawer
    var fabMenuOpen by g::fabMenuOpen
    var standaloneMenu by g::standaloneMenu
    var listRows by g::listRows
    var rollCount by g::rollCount
    var toggleA by g::toggleA
    var toggleB by g::toggleB
    var dropdownOpen by g::dropdownOpen
    var dropdownValue by g::dropdownValue
    var showStockDialog by g::showStockDialog
    var showBasicDialog by g::showBasicDialog
    var wideRailIndex by g::wideRailIndex
    val wideRailState = rememberWideNavigationRailState()
    var segSingle by g::segSingle
    var segMulti by g::segMulti
    var inputSelected by g::inputSelected
    var railIndex by g::railIndex
    val adaptive = rememberAdaptiveState()
    var showShortcuts by g::showShortcuts
    var barTab by g::barTab
    var entranceCycle by g::entranceCycle
    val cascadeProgress = remember { Animatable(0f) }
    val cascadeScope = rememberCoroutineScope()
    var showDeviceSheet by g::showDeviceSheet
    var quantity by g::quantity
    var playing by g::playing
    var chatText by g::chatText
    var passwordText by g::passwordText
    var checks by g::checks
    var view by g::view
    var styleMenuOpen by g::styleMenuOpen
    var paletteOpen by g::paletteOpen
    var timerRunning by g::timerRunning
    var muted by g::muted
    var cameraOn by g::cameraOn
    var checkedIn by g::checkedIn
    var myVote by g::myVote
    var savingDemo by g::savingDemo
    var showProgress by g::showProgress
    var myReaction by g::myReaction
    var pillTab by g::pillTab
    var heroCollapse by g::heroCollapse
    var page by g::page
    var toggleItems by g::toggleItems
    var thumbSel by g::thumbSel
    var history by g::history
    var wizardStep by g::wizardStep
    var themeSel by g::themeSel
    var nps by g::nps
    var recording by g::recording
    var playing2 by g::playing2
    var playerPos by g::playerPos
    var otpCode by g::otpCode
    var expiry by g::expiry
    var iban by g::iban
    var coupon by g::coupon
    var qty by g::qty
    var filters by g::filters
    var milestones by g::milestones

    val galleryList = rememberLazyListState()
    // Floating chrome only (owner direction: no fixed bars). The content is the
    // haze source for the glass FAB that floats over it.
    val haze = remember { HazeState() }
    val scrollScope = rememberCoroutineScope()
    val statusInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    // Lazy, not a Column: 107 sections of heavy real components must compose
    // only as they come into view, or the first frame builds the whole gallery.
    LazyColumn(
        state = galleryList,
        modifier = modifier
            .fillMaxSize()
            .hazeSource(haze)
            // Edge-to-edge (requirement): the list spans the whole screen so
            // content scrolls BEHIND the transparent system bars (and behind the
            // blur strips that sit over them); the insets are part of the list's
            // content padding, so the first and last rows stay readable.
            .widthIn(max = adaptive.contentMaxWidth)
            .fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = Space.Wide,
            end = Space.Wide,
            top = statusInset + Space.Roomy,
            bottom = navInset + Space.Roomy,
        ),
        verticalArrangement = Arrangement.spacedBy(Space.Medium),
    ) {
        // App-level filter: the FAB's segments pick which component styles
        // (or the settings page) this list shows. A local function shadows
        // nothing: it captures the LazyListScope of this column.
        fun gallerySection(title: String, content: @Composable () -> Unit) {
            if (view == GalleryView.SETTINGS) return
            val style = sectionStyle(title)
            if (view == GalleryView.STOCK && style != SectionStyle.STOCK) return
            if (view == GalleryView.CUSTOM && style != SectionStyle.CUSTOM) return
            item(key = title) { GallerySection(title, content) }
        }
        if (view == GalleryView.SETTINGS) {
            item(key = "settings") { GallerySettingsPage(settings, onSettingsChange, adaptive) }
        }
        item {

            Row(verticalAlignment = Alignment.CenterVertically) {
                MorphButton(
                    onClick = onBack,
                    containerColor = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ) { Text("Back") }
                Spacer(Modifier.width(Space.Medium))
                Column {
                    Text("Components", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Live gallery · " + adaptive.mode.label + " " + adaptive.widthDp.toInt() + "dp",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }

        gallerySection("Buttons", ::ButtonsSection)

        gallerySection("FABs — tap the FAB to cycle pair/record/stop") { FabsTapTheFabToCyclePairRecordStopSection2(g) }

        gallerySection("Chips & tags", ::ChipsTagsSection)

        gallerySection("Switches & slider") { SwitchesSliderSection2(g, modifier) }

        gallerySection("Text field") { TextFieldSection2(g, modifier) }

        gallerySection("Progress", ::ProgressSection)
        gallerySection("Segmented (PressGrowthGroup)") { SegmentedPressgrowthgroupSection2(g) }

        gallerySection("Split button + menu") { SplitButtonMenuSection2(g) }

        gallerySection("Tabs (stock, in-page sub-navigation)") { TabsStockInPageSubNavigationSection2(g) }

        gallerySection("Range slider (stock)") { RangeSliderStockSection2(g, modifier) }

        gallerySection("Dialog & sheet") { DialogSheetSection2(g) }

        gallerySection("Skeleton loading", ::SkeletonLoadingSection)


        gallerySection("Selection (stock checkbox & radio)") { SelectionStockCheckboxRadioSection2(g) }

        gallerySection("Pickers (stock date & time)") { PickersStockDateTimeSection(g, dateState, timeState) }

        gallerySection("Toast (app ToastState)") { ToastAppToaststateSection2(g, onToast) }

        gallerySection("FAB menu (custom pattern)") { FabMenuCustomPatternSection2(g, onToast) }

        gallerySection("Standalone menu") { StandaloneMenuSection2(g, onToast) }

        gallerySection("Navigation drawer (stock)") { NavigationDrawerStockSection2(g) }


        gallerySection("Tooltip (stock)", ::TooltipStockSection)

        gallerySection("List items + animated delete") { ListItemsAnimatedDeleteSection2(g, modifier) }

        gallerySection("Rolling number + reveal text") { RollingNumberRevealTextSection2(g) }

        gallerySection("Glass card shell") { GlassCardShellSection2(g, modifier) }


        gallerySection("Loading indicators (expressive)", ::LoadingIndicatorsExpressiveSection)

        gallerySection("Expressive shapes (MaterialShapes)", ::ExpressiveShapesMaterialshapesSection)

        gallerySection("Color roles (Material You)", ::ColorRolesMaterialYouSection)

        gallerySection("App bars (stock)") { AppBarsStockSection2(g) }

        gallerySection("Snackbar (stock)", ::SnackbarStockSection)

        gallerySection("Swipe to dismiss (stock)", ::SwipeToDismissStockSection)

        gallerySection("Search bar (stock)") { SearchBarStockSection2(g, modifier) }


        gallerySection("Toggle button group (expressive)") { ToggleButtonGroupExpressiveSection2(g) }

        gallerySection("Icon buttons (stock)", ::IconButtonsStockSection)

        gallerySection("Badges (stock)", ::BadgesStockSection)

        gallerySection("Exposed dropdown (stock)") { ExposedDropdownStockSection2(g, modifier) }

        gallerySection("Dialog variants (stock)") { DialogVariantsStockSection2(g) }

        gallerySection("Rich tooltip (stock)") { RichTooltipStockSection2(g) }

        gallerySection("Segmented buttons (stock)") { SegmentedButtonsStockSection2(g) }

        gallerySection("Chips (stock, more)") { ChipsStockMoreSection2(g, modifier) }

        gallerySection("Progress (stock)") { ProgressStockSection2(g, modifier) }

        gallerySection("Navigation rail (stock)") { NavigationRailStockSection2(g, modifier) }

        gallerySection("Buttons (stock)", ::ButtonsStockSection)


        gallerySection("Cards (stock)") { CardsStockSection2(g, modifier) }

        gallerySection("Short navigation bar (stock)", ::ShortNavigationBarStockSection)

        gallerySection("Wide navigation rail (stock)") { WideNavigationRailStockSection(g, modifier, wideRailState) }

        gallerySection("Dividers (stock)", ::DividersStockSection)

        gallerySection("Extended FAB (stock)", ::ExtendedFabStockSection)

        gallerySection("Basic alert dialog (stock)") { BasicAlertDialogStockSection2(g) }


        gallerySection("Adaptive layout (BLOO)") { AdaptiveLayoutBlooSection(g, modifier, adaptive) }

        gallerySection("Metric tiles (BLOO)") { MetricTilesBlooSection(g, modifier, adaptive) }

        gallerySection("Press-grow box (BLOO)", ::PressGrowBoxBlooSection)

        gallerySection("Relative time + update badge (BLOO)", ::RelativeTimeUpdateBadgeBlooSection)

        gallerySection("Legible text on glass (BLOO)") { LegibleTextOnGlassBlooSection2(g, modifier) }

        gallerySection("Meter chart (BLOO)", ::MeterChartBlooSection)


        gallerySection("Top bar (BLOO)", ::TopBarBlooSection)

        gallerySection("Floating bar (BLOO)") { FloatingBarBlooSection(g, modifier, adaptive) }

        gallerySection("Keyboard shortcuts (BLOO)") { KeyboardShortcutsBlooSection2(g) }

        gallerySection("Motion entrance (BLOO)") { MotionEntranceBlooSection2(g, modifier) }

        gallerySection("Cascade (BLOO)") { CascadeBlooSection(g, modifier, cascadeProgress, cascadeScope) }

        gallerySection("Accessibility (BLOO)", ::AccessibilityBlooSection)


        gallerySection("Tilt (BLOO)") { TiltBlooSection2(g, modifier) }

        gallerySection("Toasts pile (BLOO)") { ToastsPileBlooSection2(g, onToast) }


        gallerySection("Device sheet (BLOO)") { DeviceSheetBlooSection2(g) }

        gallerySection("Liquid glass surface (BLOO)") { LiquidGlassSurfaceBlooSection2(g, modifier) }


        gallerySection("Bottom app bar (stock)", ::BottomAppBarStockSection)

        gallerySection("Floating toolbar (stock)", ::FloatingToolbarStockSection)

        gallerySection("FAB sizes (stock)", ::FabSizesStockSection)

        gallerySection("Icon button matrix (stock)") { IconButtonMatrixStockSection2(g) }

        gallerySection("Chip matrix (stock)", ::ChipMatrixStockSection)

        gallerySection("Toggle buttons (stock)") { ToggleButtonsStockSection2(g) }

        gallerySection("Top app bars (stock variants)", ::TopAppBarsStockVariantsSection)

        gallerySection("Tabs (stock variants)") { TabsStockVariantsSection2(g) }

        gallerySection("Drawer variants (stock)", ::DrawerVariantsStockSection)

        gallerySection("Text fields (stock)") { TextFieldsStockSection2(g, modifier) }

        gallerySection("Tri-state + drag handle (stock)", ::TriStateDragHandleStockSection)


        gallerySection("Search bar family (stock)", ::SearchBarFamilyStockSection)

        gallerySection("Loading indicators (stock)", ::LoadingIndicatorsStockSection)

        gallerySection("Secure text field (stock)", ::SecureTextFieldStockSection)

        gallerySection("Vertical slider (stock)", ::VerticalSliderStockSection)

        gallerySection("Modal wide navigation rail (stock)", ::ModalWideNavigationRailStockSection)

        gallerySection("Menu item variants (stock)") { MenuItemVariantsStockSection2(g) }

        gallerySection("Bottom sheet scaffold (stock)", ::BottomSheetScaffoldStockSection)

        gallerySection("Flexible bottom app bar (stock)", ::FlexibleBottomAppBarStockSection)

        gallerySection("Date range picker (stock)", ::DateRangePickerStockSection)

        gallerySection("Scrollable tab rows (stock)") { ScrollableTabRowsStockSection2(g) }


        gallerySection("FAB menu + toggle (stock expressive)") { FabMenuToggleStockExpressiveSection2(g) }

        gallerySection("Segmented list items (stock)", ::SegmentedListItemsStockSection)

        gallerySection("Scrim (stock)") { ScrimStockSection2(g, modifier) }

        gallerySection("Expanded search bar (stock)", ::ExpandedSearchBarStockSection)


        gallerySection("App bar row + column (expressive)") { AppBarRowColumnExpressiveSection2(g) }


        gallerySection("Empty & error states (BLOO)") { EmptyErrorStatesBlooSection2(g, onToast) }

        gallerySection("Settings group (BLOO)") { SettingsGroupBlooSection2(g, onToast) }

        gallerySection("Chat bubbles (BLOO)") { ChatBubblesBlooSection2(g) }

        gallerySection("Data table (BLOO)", ::DataTableBlooSection)

        gallerySection("Wizard stepper (BLOO)", ::WizardStepperBlooSection)

        gallerySection("Tag editor (BLOO)", ::TagEditorBlooSection)

        gallerySection("Gauge + sparkline (BLOO)", ::GaugeSparklineBlooSection)


        gallerySection("Notices (BLOO)") { NoticesBlooSection2(g, onToast) }

        gallerySection("Stat cards (BLOO)") { StatCardsBlooSection2(g, modifier) }

        gallerySection("Quantity stepper (BLOO)") { QuantityStepperBlooSection2(g) }

        gallerySection("PIN input (BLOO)") { PinInputBlooSection2(g, onToast) }

        gallerySection("Rating (BLOO)", ::RatingBlooSection)

        gallerySection("Media player (BLOO)") { MediaPlayerBlooSection2(g) }

        gallerySection("Onboarding pager (BLOO)") { OnboardingPagerBlooSection2(g, onToast) }

        gallerySection("Code block (BLOO)") { CodeBlockBlooSection2(g, onToast) }


        gallerySection("Map + popup (BLOO)", ::MapPopupBlooSection)

        gallerySection("Timeline (BLOO)", ::TimelineBlooSection)

        gallerySection("Calendar heatmap (BLOO)", ::CalendarHeatmapBlooSection)

        gallerySection("Avatar header (BLOO)") { AvatarHeaderBlooSection2(g, onToast) }






        gallerySection("Charts (BLOO)", ::ChartsBlooSection)

        gallerySection("Avatar stack + file row (BLOO)") { AvatarStackFileRowBlooSection2(g, onToast) }

        gallerySection("Detail rows + breadcrumbs (BLOO)") { DetailRowsBreadcrumbsBlooSection2(g, onToast) }

        gallerySection("Checklist (BLOO)") { ChecklistBlooSection2(g) }

        gallerySection("Password + chat input (BLOO)") { PasswordChatInputBlooSection2(g, onToast) }

        gallerySection("Expandable card (BLOO)", ::ExpandableCardBlooSection)

        gallerySection("Feed rows (BLOO)") { FeedRowsBlooSection2(g, onToast) }

        gallerySection("Poll (BLOO)") { PollBlooSection2(g, onToast) }

        gallerySection("Live indicators (BLOO)", ::LiveIndicatorsBlooSection)

        gallerySection("Date navigator (BLOO)", ::DateNavigatorBlooSection)

        gallerySection("Command palette (BLOO)") { CommandPaletteBlooSection2(g) }

        gallerySection("Plans + order (BLOO)") { PlansOrderBlooSection2(g, modifier, onToast) }

        gallerySection("Sign-in + permission (BLOO)") { SignInPermissionBlooSection2(g, onToast) }

        gallerySection("Number pad + swatches (BLOO)", ::NumberPadSwatchesBlooSection)

        gallerySection("Timer + carousel (BLOO)") { TimerCarouselBlooSection2(g, modifier) }

        gallerySection("Hold to confirm + success (BLOO)") { HoldToConfirmSuccessBlooSection2(g, onToast) }

        gallerySection("Selection bar + photo grid (BLOO)") { SelectionBarPhotoGridBlooSection2(g, onToast) }

        gallerySection("Call controls (BLOO)") { CallControlsBlooSection2(g, onToast) }

        gallerySection("Ticket + segmented progress (BLOO)", ::TicketSegmentedProgressBlooSection)

        gallerySection("Sticky headers + collapsing panel (BLOO)") { StickyHeadersCollapsingPanelBlooSection2(g, onToast) }

        gallerySection("Vote + share (BLOO)") { VoteShareBlooSection2(g, onToast) }

        gallerySection("Copyable + typing + loading (BLOO)") { CopyableTypingLoadingBlooSection2(g, onToast) }

        gallerySection("Comparison table (BLOO)", ::ComparisonTableBlooSection)

        gallerySection("Section header + reactions (BLOO)") { SectionHeaderReactionsBlooSection(g, onToast) }

        gallerySection("Presence avatars (BLOO)", ::PresenceAvatarsBlooSection)

        gallerySection("Swipe tabs (BLOO)", ::SwipeTabsBlooSection)

        gallerySection("Progress dialog + update (BLOO)") { ProgressDialogUpdateBlooSection2(g, onToast) }

        gallerySection("Search highlight (BLOO)") { SearchHighlightBlooSection2(g) }

        gallerySection("Chat rows (BLOO)", ::ChatRowsBlooSection)

        gallerySection("Transfers (BLOO)") { TransfersBlooSection2(g, onToast) }

        gallerySection("Stories + pill tabs (BLOO)") { StoriesPillTabsBlooSection2(g, onToast) }

        gallerySection("Collapsing hero + countdown (BLOO)") { CollapsingHeroCountdownBlooSection2(g) }

        gallerySection("Language rows (BLOO)", ::LanguageRowsBlooSection)

        gallerySection("Inline edit (BLOO)", ::InlineEditBlooSection)

        gallerySection("Camera viewfinder (BLOO)") { CameraViewfinderBlooSection2(g, onToast) }

        gallerySection("Media: audio + video (BLOO)") { MediaAudioVideoBlooSection2(g, onToast) }

        gallerySection("Pull quote (BLOO)", ::PullQuoteBlooSection)

        gallerySection("Emoji picker (BLOO)", ::EmojiPickerBlooSection)

        gallerySection("Pagination (BLOO)") { PaginationBlooSection2(g) }

        gallerySection("Searchable settings (BLOO)", ::SearchableSettingsBlooSection)

        gallerySection("Toggle group (BLOO)") { ToggleGroupBlooSection2(g) }

        gallerySection("Vertical stepper + contents (BLOO)", ::VerticalStepperContentsBlooSection)

        gallerySection("Thumbnails + tag cloud + avatar (BLOO)") { ThumbnailsTagCloudAvatarBlooSection2(g, onToast) }

        gallerySection("Banner carousel (BLOO)", ::BannerCarouselBlooSection)

        gallerySection("Search history (BLOO)") { SearchHistoryBlooSection2(g, onToast) }

        gallerySection("Success screen (BLOO)") { SuccessScreenBlooSection2(g, onToast) }

        gallerySection("Diff block (BLOO)", ::DiffBlockBlooSection)

        gallerySection("Rating summary + ring (BLOO)", ::RatingSummaryRingBlooSection)

        gallerySection("Wave divider (BLOO)", ::WaveDividerBlooSection)

        gallerySection("Week strip + habits (BLOO)", ::WeekStripHabitsBlooSection)

        gallerySection("Month calendar (BLOO)", ::MonthCalendarBlooSection)

        gallerySection("Wallet card (BLOO)") { WalletCardBlooSection2(g) }

        gallerySection("Image pager (BLOO)", ::ImagePagerBlooSection)

        gallerySection("Confetti (BLOO)", ::ConfettiBlooSection)

        gallerySection("Compass + battery (BLOO)", ::CompassBatteryBlooSection)

        gallerySection("Connection card (BLOO)") { ConnectionCardBlooSection2(g, onToast) }

        gallerySection("Weather + album (BLOO)") { WeatherAlbumBlooSection2(g, modifier, onToast) }

        gallerySection("Achievements + quest (BLOO)", ::AchievementsQuestBlooSection)

        gallerySection("Kanban board (BLOO)") { KanbanBoardBlooSection2(g, onToast) }

        gallerySection("Chat separators + events (BLOO)", ::ChatSeparatorsEventsBlooSection)

        gallerySection("Profile cover + themes (BLOO)") { ProfileCoverThemesBlooSection2(g, onToast) }

        gallerySection("Activity rings + progress (BLOO)", ::ActivityRingsProgressBlooSection)

        gallerySection("Wizard card (BLOO)") { WizardCardBlooSection2(g, onToast) }

        gallerySection("Reorderable list (BLOO)", ::ReorderableListBlooSection)

        gallerySection("Typography specimen (BLOO)") { TypographySpecimenBlooSection2(g) }

        gallerySection("Surface levels (BLOO)", ::SurfaceLevelsBlooSection)

        gallerySection("Icon grid (BLOO)") { IconGridBlooSection2(g, modifier) }

        gallerySection("Signature pad (BLOO)", ::SignaturePadBlooSection)

        gallerySection("Marquee + divider (BLOO)") { MarqueeDividerBlooSection2(g) }

        gallerySection("Call grid (BLOO)") { CallGridBlooSection2(g) }

        gallerySection("Music queue (BLOO)", ::MusicQueueBlooSection)

        gallerySection("Zoomable image (BLOO)", ::ZoomableImageBlooSection)

        gallerySection("Coach mark + NPS (BLOO)") { CoachMarkNpsBlooSection(g, onToast) }

        gallerySection("Survey (BLOO)", ::SurveyBlooSection)

        gallerySection("Speed test + credits (BLOO)", ::SpeedTestCreditsBlooSection)

        gallerySection("Splash view (BLOO)", ::SplashViewBlooSection)

        gallerySection("Ad banner (BLOO)", ::AdBannerBlooSection)

        gallerySection("Split pane (BLOO)") { SplitPaneBlooSection2(g, modifier) }

        gallerySection("Trim bar (BLOO)", ::TrimBarBlooSection)

        gallerySection("Trend + recorder (BLOO)") { TrendRecorderBlooSection2(g) }

        gallerySection("Player (BLOO)") { PlayerBlooSection2(g) }

        gallerySection("Hue slider + weather strip (BLOO)", ::HueSliderWeatherStripBlooSection)

        gallerySection("Contrast checker (BLOO)", ::ContrastCheckerBlooSection)

        gallerySection("Unit converter (BLOO)", ::UnitConverterBlooSection)

        gallerySection("Fields (BLOO)", ::FieldsBlooSection)

        gallerySection("Selection list (BLOO)", ::SelectionListBlooSection)

        gallerySection("Before/after slider (BLOO)", ::BeforeAfterSliderBlooSection)

        gallerySection("Sortable table (BLOO)", ::SortableTableBlooSection)

        gallerySection("Rating breakdown (BLOO)", ::RatingBreakdownBlooSection)

        gallerySection("Vertical timeline (BLOO)", ::VerticalTimelineBlooSection)

        gallerySection("OTP + inbox (BLOO)") { OtpInboxBlooSection2(g, modifier) }

        gallerySection("Stopwatch + transfer (BLOO)", ::StopwatchTransferBlooSection)

        gallerySection("Swatches + segments (BLOO)", ::SwatchesSegmentsBlooSection)

        gallerySection("FAQ + metrics (BLOO)") { FaqMetricsBlooSection2(g) }

        gallerySection("Tags (BLOO)", ::TagsBlooSection)

        gallerySection("Credit card (BLOO)") { CreditCardBlooSection2(g) }

        gallerySection("Pagination, page numbers (BLOO)") { PaginationPageNumbersBlooSection2(g) }

        gallerySection("Avatars + breadcrumbs (BLOO)", ::AvatarsBreadcrumbsBlooSection)

        gallerySection("Countdown (BLOO)", ::CountdownBlooSection)

        gallerySection("Spark bars + file row (BLOO)", ::SparkBarsFileRowBlooSection)

        gallerySection("Password strength (BLOO)", ::PasswordStrengthBlooSection)

        gallerySection("Payment fields (BLOO)") { PaymentFieldsBlooSection2(g) }

        gallerySection("Coupon (BLOO)") { CouponBlooSection2(g) }

        gallerySection("Numeric stepper (BLOO)") { NumericStepperBlooSection2(g) }

        gallerySection("Filter chips (BLOO)") { FilterChipsBlooSection2(g) }

        gallerySection("Stacked bar (BLOO)", ::StackedBarBlooSection)

        gallerySection("Skeleton list (BLOO)", ::SkeletonListBlooSection)

        gallerySection("Receipt (BLOO)", ::ReceiptBlooSection)

        gallerySection("Quota + time ago (BLOO)", ::QuotaTimeAgoBlooSection)

        gallerySection("Rating input (BLOO)", ::RatingInputBlooSection)

        gallerySection("Address form (BLOO)", ::AddressFormBlooSection)

        gallerySection("Checkout summary (BLOO)", ::CheckoutSummaryBlooSection)

        gallerySection("Segmented gauge (BLOO)", ::SegmentedGaugeBlooSection)

        gallerySection("Promo carousel (BLOO)", ::PromoCarouselBlooSection)

        gallerySection("Masked inputs (BLOO)", ::MaskedInputsBlooSection)

        gallerySection("Order tracking (BLOO)", ::OrderTrackingBlooSection)

        gallerySection("Settings matrix (BLOO)", ::SettingsMatrixBlooSection)

        gallerySection("Invoice (BLOO)", ::InvoiceBlooSection)

        gallerySection("Bandwidth + price badge (BLOO)", ::BandwidthPriceBadgeBlooSection)

        gallerySection("Mini wizard (BLOO)", ::MiniWizardBlooSection)

        gallerySection("Comment thread (BLOO)", ::CommentThreadBlooSection)

        gallerySection("Uptime bars (BLOO)", ::UptimeBarsBlooSection)

        gallerySection("Macro summary (BLOO)", ::MacroSummaryBlooSection)

        gallerySection("Seat picker (BLOO)", ::SeatPickerBlooSection)

        gallerySection("Kanban + audio (BLOO)", ::KanbanAudioBlooSection)

        gallerySection("BMI + ETA (BLOO)", ::BmiEtaBlooSection)

        gallerySection("Poll results (BLOO)", ::PollResultsBlooSection)

        gallerySection("Heatmap + flags (BLOO)", ::HeatmapFlagsBlooSection)

        gallerySection("Battery + Wi-Fi (BLOO)", ::BatteryWiFiBlooSection)

        gallerySection("Serial + CSV (BLOO)", ::SerialCsvBlooSection)

        gallerySection("Tier comparison (BLOO)", ::TierComparisonBlooSection)

        gallerySection("Downloads (BLOO)", ::DownloadsBlooSection)

        gallerySection("Permission + speed test (BLOO)", ::PermissionSpeedTestBlooSection)

        gallerySection("Release notes + logs (BLOO)", ::ReleaseNotesLogsBlooSection)

        gallerySection("Retry + connectivity (BLOO)", ::RetryConnectivityBlooSection)

        gallerySection("Validation + version bump (BLOO)", ::ValidationVersionBumpBlooSection)

        gallerySection("Time slots (BLOO)", ::TimeSlotsBlooSection)

        gallerySection("Milestones (BLOO)") { MilestonesBlooSection2(g) }

        gallerySection("Severity banners (BLOO)", ::SeverityBannersBlooSection)

        gallerySection("Storage + agenda (BLOO)", ::StorageAgendaBlooSection)

        gallerySection("Empty state (BLOO)") { EmptyStateBlooSection2(g) }

        gallerySection("Redaction + reading (BLOO)") { RedactionReadingBlooSection2(g) }

        gallerySection("Ops summary (BLOO)") { OpsSummaryBlooSection2(g) }

        gallerySection("Cycle + ETA (BLOO)", ::CycleEtaBlooSection)

        gallerySection("Agenda (BLOO)", ::AgendaBlooSection)

        gallerySection("Recent + status tones (BLOO)", ::RecentStatusTonesBlooSection)

        gallerySection("Risk + split (BLOO)", ::RiskSplitBlooSection)

        gallerySection("Promo + compatibility (BLOO)", ::PromoCompatibilityBlooSection)

        gallerySection("Weighted checklist (BLOO)", ::WeightedChecklistBlooSection)

        gallerySection("Tip + pass/fail (BLOO)", ::TipPassFailBlooSection)

        gallerySection("Files + availability (BLOO)", ::FilesAvailabilityBlooSection)

        gallerySection("Distance (BLOO)", ::DistanceBlooSection)

        gallerySection("Loan + slug (BLOO)", ::LoanSlugBlooSection)

        gallerySection("Stock + age/speed (BLOO)", ::StockAgeSpeedBlooSection)

        gallerySection("Roman + temp (BLOO)", ::RomanTempBlooSection)

        gallerySection("Ellipsis + rank (BLOO)") { EllipsisRankBlooSection2(g) }

        gallerySection("ID + pace (BLOO)", ::IdPaceBlooSection)

        gallerySection("Savings + HTTP (BLOO)", ::SavingsHttpBlooSection)

        gallerySection("Fuel + data cap (BLOO)", ::FuelDataCapBlooSection)

        gallerySection("Priority + names (BLOO)", ::PriorityNamesBlooSection)

        gallerySection("Shipping weight (BLOO)", ::ShippingWeightBlooSection)

        gallerySection("Discount + reading (BLOO)", ::DiscountReadingBlooSection)

        gallerySection("Curve + renewal (BLOO)", ::CurveRenewalBlooSection)

        gallerySection("URL + headroom (BLOO)", ::UrlHeadroomBlooSection)

        gallerySection("Cost per day + bulk (BLOO)", ::CostPerDayBulkBlooSection)

        gallerySection("Shelf progress (BLOO)", ::ShelfProgressBlooSection)

        gallerySection("Gym volume (BLOO)", ::GymVolumeBlooSection)

        gallerySection("Entropy + RSVP (BLOO)", ::EntropyRsvpBlooSection)

        gallerySection("Unit price + ETA (BLOO)", ::UnitPriceEtaBlooSection)

        gallerySection("Lease + grocery (BLOO)", ::LeaseGroceryBlooSection)

        gallerySection("Water/score + size (BLOO)", ::WaterScoreSizeBlooSection)

        gallerySection("Occupancy + battery ETA (BLOO)", ::OccupancyBatteryEtaBlooSection)

        gallerySection("ISBN + coupon + tracking (BLOO)", ::IsbnCouponTrackingBlooSection)

        gallerySection("HR zone (BLOO)", ::HrZoneBlooSection)

        gallerySection("ROI + WPM (BLOO)", ::RoiWpmBlooSection)

        gallerySection("MIME guess (BLOO)", ::MimeGuessBlooSection)

        gallerySection("LTV (BLOO)", ::LtvBlooSection)

        gallerySection("Overlap + volume (BLOO)", ::OverlapVolumeBlooSection)

        gallerySection("Readability + majority (BLOO)", ::ReadabilityMajorityBlooSection)

        gallerySection("Rate limit (BLOO)", ::RateLimitBlooSection)

        gallerySection("Email + comfort (BLOO)", ::EmailComfortBlooSection)

        gallerySection("Burn rate + seat (BLOO)", ::BurnRateSeatBlooSection)

        gallerySection("1RM (BLOO)", ::RmBlooSection)

        gallerySection("Subscription + tags (BLOO)") { SubscriptionTagsBlooSection2(g) }

        gallerySection("Charge + waitlist (BLOO)", ::ChargeWaitlistBlooSection)

        gallerySection("GPA + interest (BLOO)", ::GpaInterestBlooSection)

        gallerySection("Username + color (BLOO)", ::UsernameColorBlooSection)

        gallerySection("Category sums (BLOO)", ::CategorySumsBlooSection)

        gallerySection("Text stats (BLOO)") { TextStatsBlooSection2(g) }

        gallerySection("Recipe + carbon (BLOO)", ::RecipeCarbonBlooSection)

        gallerySection("Truncate + dose (BLOO)") { TruncateDoseBlooSection2(g) }

        gallerySection("Latency + chunks (BLOO)", ::LatencyChunksBlooSection)

        gallerySection("Solar + milestones (BLOO)", ::SolarMilestonesBlooSection)

        gallerySection("Initials (BLOO)", ::InitialsBlooSection)

        gallerySection("Subject + steps (BLOO)", ::SubjectStepsBlooSection)

        gallerySection("Parking + split (BLOO)", ::ParkingSplitBlooSection)

        gallerySection("Dedupe name (BLOO)", ::DedupeNameBlooSection)
    }

        if (showDrawer) {
            val drawerState = rememberDrawerState(DrawerValue.Closed)
            androidx.compose.runtime.LaunchedEffect(Unit) { drawerState.open() }
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    androidx.compose.material3.Surface(
                        Modifier.fillMaxHeight().width(300.dp),
                        color = colors.surfaceContainerLow,
                    ) {
                    Column(Modifier.statusBarsPadding().padding(Space.Roomy), verticalArrangement = Arrangement.spacedBy(Space.Small)) {
                        Text("Drawer", style = MaterialTheme.typography.titleMedium)
                        NavigationDrawerItem(
                            label = { Text("Meter") }, selected = true,
                            onClick = { showDrawer = false },
                        )
                        NavigationDrawerItem(
                            label = { Text("Settings") }, selected = false,
                            onClick = { showDrawer = false },
                        )
                    }
                    }
                },
            ) {
                androidx.compose.material3.Surface(Modifier.fillMaxSize(), color = colors.surface) {
                    Column(Modifier.statusBarsPadding().padding(Space.Wide)) {
                        Text("Content behind the drawer", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(Space.Medium))
                        MorphButton(onClick = { showDrawer = false }) { Text("Close drawer") }
                    }
                }
            }
        }


        if (showDialog) {
            GlassAlertDialog(
                onDismissRequest = { showDialog = false },
                icon = {
                    IconBadge(icon = R.drawable.ic_delete, container = colors.errorContainer, content = colors.onErrorContainer, size = 52.dp)
                },
                title = "Delete this log?",
                text = { Text("The session and its samples are removed from this device. This cannot be undone.") },
                buttons = {
                    MorphButton(
                        onClick = { showDialog = false },
                        containerColor = colors.errorContainer,
                        contentColor = colors.onErrorContainer,
                    ) { Text("Delete") }
                    TextButton(onClick = { showDialog = false }) { Text("Cancel") }
                },
            )
        }



























































































































































































































































        if (showStockDialog) {
            AlertDialog(
                onDismissRequest = { showStockDialog = false },
                icon = { Icon(painterResource(R.drawable.ic_delete), null) },
                title = { Text("Delete this log?") },
                text = { Text("Stock M3 AlertDialog with icon, title, body and confirm/dismiss actions.") },
                confirmButton = {
                    TextButton(onClick = { showStockDialog = false }) { Text("Delete") }
                },
                dismissButton = {
                    TextButton(onClick = { showStockDialog = false }) { Text("Cancel") }
                },
            )
        }

        if (showShortcuts) {
            ShortcutsDialog(onDismiss = { showShortcuts = false })
        }

        if (showDeviceSheet) {
            DeviceSheet(
                ui = MeterUiState(
                    scan = ScanState(
                        scanning = false,
                        devices = listOf(
                            DiscoveredDevice("AA:BB:CC:DD:EE:01", "FNB58", -52, isFnb = true),
                            DiscoveredDevice("AA:BB:CC:DD:EE:02", "FNB48P", -67, isFnb = true),
                            DiscoveredDevice("11:22:33:44:55:66", "Headphones", -81, isFnb = false),
                        ),
                    ),
                ),
                onDismiss = { showDeviceSheet = false },
                onStartScan = {},
                onStopScan = {},
                onConnect = { _, _ -> showDeviceSheet = false },
                onConnectDemo = { showDeviceSheet = false },
                onDisconnect = {},
            )
        }

        if (showBasicDialog) {
            BasicAlertDialog(onDismissRequest = { showBasicDialog = false }) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    tonalElevation = Space.Cozy,
                    color = colors.surfaceContainerHigh,
                ) {
                    Column(Modifier.padding(Space.Loose), verticalArrangement = Arrangement.spacedBy(Space.Medium)) {
                        Text("BasicAlertDialog", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "A bare dialog slot - you supply the surface and content.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                        TextButton(onClick = { showBasicDialog = false }) { Text("Got it") }
                    }
                }
            }
        }

        if (showSheet) {
            ModalBottomSheet(
                onDismissRequest = { showSheet = false },
                sheetState = sheetState,
            ) {
                Column(Modifier.padding(horizontal = Space.Wide)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(icon = R.drawable.ic_bluetooth, size = Space.Gap)
                        Spacer(Modifier.width(Space.Medium))
                        Column(Modifier.weight(1f)) {
                            Text("Meter options", style = MaterialTheme.typography.titleLarge)
                            Text("Connected over Bluetooth LE", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                        MorphIconButton(onClick = { showSheet = false }, description = "Close") {
                            Icon(painterResource(R.drawable.ic_close), null)
                        }
                    }
                    Spacer(Modifier.height(Space.Medium))
                    listOf(
                        Triple(R.drawable.ic_bolt, "Live readings", "Voltage, current and power"),
                        Triple(R.drawable.ic_flag, "Logging", "Recording to a session"),
                        Triple(R.drawable.ic_battery_full, "Energy", "1.24 Ah this session"),
                    ).forEach { (icon, title, subtitle) ->
                        Row(
                            Modifier.fillMaxWidth().clickable { showSheet = false }.padding(vertical = Space.Medium),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(painterResource(icon), null, Modifier.size(22.dp), tint = colors.primary)
                            Spacer(Modifier.width(Space.Trim))
                            Column(Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleSmall)
                                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                            }
                            Icon(painterResource(R.drawable.ic_chevron_right), null, Modifier.size(18.dp), tint = colors.onSurfaceVariant)
                        }
                        HorizontalDivider()
                    }
                    Spacer(Modifier.height(Space.Roomy))
                    MorphButton(onClick = { showSheet = false }, modifier = Modifier.fillMaxWidth()) {
                        Text("Done")
                    }
                    Spacer(Modifier.height(Space.Deep))
                }
            }
        }

        if (showDate) {
            DatePickerDialog(
                onDismissRequest = { showDate = false },
                confirmButton = {
                    TextButton(onClick = { showDate = false }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { showDate = false }) { Text("Cancel") }
                },
            ) {
                DatePicker(state = dateState)
            }
        }

        if (showTime) {
            TimePickerDialog(
                onDismissRequest = { showTime = false },
                confirmButton = {
                    TextButton(onClick = { showTime = false }) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { showTime = false }) { Text("Cancel") }
                },
                title = { Text("Select time") },
            ) {
                TimePicker(state = timeState)
            }
        }
        // Transparent system bars, progressive acrylic behind them: strongest at
        // the edge, faint inward. The top spans the status bar; the bottom is a
        // pill hugging the gesture bar, not the whole width.
        ProgressiveBlur(
            hazeState = haze,
            edge = BlurEdge.TOP,
            // thin: exactly the status bar, nothing more
            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().height(statusInset),
            blur = Space.Small,
        )
        ProgressiveBlur(
            hazeState = haze,
            edge = BlurEdge.BOTTOM,
            shape = CircleShape,
            // just behind the gesture bar, around it only
            modifier = Modifier.align(Alignment.BottomCenter).width(220.dp).height(navInset),
            blur = Space.Small,
            fuzzSides = true,
        )

        ProgressDialog(
            visible = showProgress,
            message = "Exporting session…",
            progress = 0.4f,
            onCancel = { showProgress = false },
        )

        CommandPalette(
            visible = paletteOpen,
            commands = remember {
                listOf(
                    PaletteCommand("pair", "Pair a meter", hint = "Ctrl P", keywords = listOf("bluetooth", "connect")),
                    PaletteCommand("log", "Start logging", hint = "Ctrl L"),
                    PaletteCommand("export", "Export newest log", hint = "Ctrl E", keywords = listOf("csv", "share")),
                    PaletteCommand("gallery", "Open the gallery", keywords = listOf("components", "test")),
                    PaletteCommand("settings", "Settings", keywords = listOf("theme", "font", "about")),
                )
            },
            onDismiss = { paletteOpen = false },
            onCommand = { onToast(it.title) },
        )

        // The app FAB: the stock expressive FAB menu picks the component style
        // (stock, custom, settings). One real component, one glass surface.
        FloatingActionButtonMenu(
            expanded = styleMenuOpen,
            modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(end = Space.Wide, bottom = Space.Wide),
            button = {
                LiquidGlassSurface(shape = CircleShape, hazeState = haze) {
                    MorphIconButton(onClick = { styleMenuOpen = !styleMenuOpen }, description = "Component styles menu") {
                        Icon(painterResource(view.icon), null, tint = colors.primary)
                    }
                }
            },
        ) {
            GalleryView.entries.forEach { entry ->
                FloatingActionButtonMenuItem(
                    onClick = {
                        view = entry
                        styleMenuOpen = false
                        scrollScope.launch { galleryList.animateScrollToItem(0) }
                    },
                    text = { Text(entry.label) },
                    icon = { Icon(painterResource(entry.icon), null) },
                )
            }
        }
    }
}

@Composable
private fun GallerySettingsPageBackend(settings: AppSettings, onChange: (AppSettings) -> Unit, adaptive: com.lordreset.fnb58.ui.components.AdaptiveState) {
    val colors = MaterialTheme.colorScheme
    Text("Settings", style = MaterialTheme.typography.headlineSmall)
    Text(
        "The gallery's own preferences - they drive the real theme.",
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
    )
    SettingsGroup(title = "Appearance") {
        SettingRow(icon = R.drawable.ic_dark_mode, title = "Theme", subtitle = settings.themeMode.label)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = Space.Roomy)) {
            ThemeMode.entries.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = settings.themeMode == mode,
                    onClick = { onChange(settings.copy(themeMode = mode)) },
                    shape = SegmentedButtonDefaults.itemShape(index, ThemeMode.entries.size),
                ) { Text(mode.label) }
            }
        }
        HorizontalDivider(Modifier.padding(vertical = Space.Small))
        SettingRow(icon = R.drawable.ic_auto_awesome, title = "Colour", subtitle = settings.palette.label)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = Space.Roomy)) {
            PaletteSource.entries.forEachIndexed { index, source ->
                SegmentedButton(
                    selected = settings.palette == source,
                    onClick = { onChange(settings.copy(palette = source)) },
                    shape = SegmentedButtonDefaults.itemShape(index, PaletteSource.entries.size),
                ) { Text(source.label) }
            }
        }
        if (settings.palette == PaletteSource.CUSTOM) {
            Slider(
                value = settings.customHue,
                onValueChange = { onChange(settings.copy(customHue = it)) },
                valueRange = 0f..360f,
                modifier = Modifier.fillMaxWidth().padding(horizontal = Space.Roomy),
            )
        }
        HorizontalDivider()
        SettingRow(icon = R.drawable.ic_flag, title = "Font", subtitle = settings.font.label)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = Space.Roomy)) {
            FontChoice.entries.forEachIndexed { index, choice ->
                SegmentedButton(
                    selected = settings.font == choice,
                    onClick = { onChange(settings.copy(font = choice)) },
                    shape = SegmentedButtonDefaults.itemShape(index, FontChoice.entries.size),
                ) { Text(choice.label) }
            }
        }
        Spacer(Modifier.height(Space.Small))
    }
    SettingsGroup(title = "Motion & feel") {
        SettingRow(icon = R.drawable.ic_speed, title = "Reduce motion", trailing = {
            Switch(checked = settings.reduceMotion, onCheckedChange = { onChange(settings.copy(reduceMotion = it)) })
        })
        HorizontalDivider()
        SettingRow(icon = R.drawable.ic_bolt, title = "Haptics", trailing = {
            Switch(checked = settings.haptics, onCheckedChange = { onChange(settings.copy(haptics = it)) })
        })
        HorizontalDivider()
        SettingRow(icon = R.drawable.ic_flash_on, title = "Liquid glass", trailing = {
            Switch(checked = settings.liquidGlass, onCheckedChange = { onChange(settings.copy(liquidGlass = it)) })
        })
    }
    SettingsGroup(title = "This window") {
        SettingRow(icon = R.drawable.ic_smartphone, title = adaptive.mode.label + " layout", subtitle = adaptive.widthDp.toInt().toString() + " x " + adaptive.heightDp.toInt().toString() + " dp")
        HorizontalDivider()
        SettingRow(icon = R.drawable.ic_refresh, title = "Reset settings", onClick = { onChange(AppSettings()) })
    }
    SettingsGroup(title = "About") {
        SettingRow(icon = R.drawable.ic_science, title = "M3 Gallery", subtitle = "Material 3 test app · built from FNB Studio")
    }
    Spacer(Modifier.height(80.dp))
}

@Composable
private fun GallerySectionBackend(title: String, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fadeSlideEntrance(entranceKey = "gallery:" + title)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = colors.onSurfaceVariant)
        androidx.compose.material3.Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
            Column(
                Modifier.padding(Space.Roomy),
                verticalArrangement = Arrangement.spacedBy(Space.Medium),
            ) { content() }
        }
    }
}

@Composable
private fun ButtonsSectionBackend() {
        val colors = MaterialTheme.colorScheme
            MorphButton(onClick = {}) { Text("Filled") }
            MorphButton(
                onClick = {}, containerColor = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            ) { Text("Tonal") }
            MorphButton(
                onClick = {}, containerColor = androidx.compose.ui.graphics.Color.Transparent,
                activeContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                border = BorderStroke(Space.Hairline, colors.outline),
                contentColor = colors.primary,
            ) { Text("Outlined") }
            MorphButton(
                onClick = {}, containerColor = androidx.compose.ui.graphics.Color.Transparent,
                activeContainerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentColor = colors.primary,
            ) { Text("Text") }
            MorphButton(onClick = {}, enabled = false) { Text("Disabled") }
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                MorphIconButton(onClick = {}, description = "Filled icon") {
                    Icon(painterResource(R.drawable.ic_flash_on), null)
                }
                MorphIconButton(onClick = {}, description = "Danger icon", filled = true, danger = true) {
                    Icon(painterResource(R.drawable.ic_stop), null)
                }
                BadgedBox(badge = { Badge { Text("3") } }) {
                    MorphIconButton(onClick = {}, description = "Badged") {
                        Icon(painterResource(R.drawable.ic_thermostat), null)
                    }
                }
            }
       
}

@Composable
private fun ProgressSectionBackend() {
        val colors = MaterialTheme.colorScheme
            LinearWavyProgressIndicator(Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Roomy)) {
                CircularWavyProgressIndicator()
                Text("Streaming…", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
       
}

@Composable
private fun SkeletonLoadingSectionBackend() {
            SkeletonBox(Modifier.fillMaxWidth().height(Space.Wide))
            SkeletonBox(Modifier.fillMaxWidth(0.7f).height(Space.Wide))
            SkeletonBox(Modifier.fillMaxWidth().height(72.dp))
       
}

@Composable
private fun TooltipStockSectionBackend() {
            TooltipBox(
                positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                tooltip = { PlainTooltip { Text("Tooltips say more") } },
                state = rememberTooltipState(),
            ) {
                MorphButton(onClick = {}) { Text("Long-press me") }
            }
       
}

@Composable
private fun LoadingIndicatorsExpressiveSectionBackend() {
        val colors = MaterialTheme.colorScheme
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Wide)) {
                LoadingIndicator()
                ContainedLoadingIndicator()
                Text("Scanning…", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
       
}

@Composable
private fun ExpressiveShapesMaterialshapesSectionBackend() {
        val colors = MaterialTheme.colorScheme
            val allShapes = listOf(
                "Circle" to MaterialShapes.Circle, "Square" to MaterialShapes.Square,
                "Slanted" to MaterialShapes.Slanted, "Arch" to MaterialShapes.Arch,
                "Fan" to MaterialShapes.Fan, "Arrow" to MaterialShapes.Arrow,
                "SemiCircle" to MaterialShapes.SemiCircle, "Oval" to MaterialShapes.Oval,
                "Pill" to MaterialShapes.Pill, "Triangle" to MaterialShapes.Triangle,
                "Diamond" to MaterialShapes.Diamond, "ClamShell" to MaterialShapes.ClamShell,
                "Pentagon" to MaterialShapes.Pentagon, "Gem" to MaterialShapes.Gem,
                "Sunny" to MaterialShapes.Sunny, "VerySunny" to MaterialShapes.VerySunny,
                "Cookie4Sided" to MaterialShapes.Cookie4Sided, "Cookie6Sided" to MaterialShapes.Cookie6Sided,
                "Cookie7Sided" to MaterialShapes.Cookie7Sided, "Cookie9Sided" to MaterialShapes.Cookie9Sided,
                "Cookie12Sided" to MaterialShapes.Cookie12Sided, "Ghostish" to MaterialShapes.Ghostish,
                "Clover4Leaf" to MaterialShapes.Clover4Leaf, "Clover8Leaf" to MaterialShapes.Clover8Leaf,
                "Burst" to MaterialShapes.Burst, "SoftBurst" to MaterialShapes.SoftBurst,
                "Boom" to MaterialShapes.Boom, "SoftBoom" to MaterialShapes.SoftBoom,
                "Flower" to MaterialShapes.Flower, "Puffy" to MaterialShapes.Puffy,
                "PuffyDiamond" to MaterialShapes.PuffyDiamond, "PixelCircle" to MaterialShapes.PixelCircle,
                "PixelTriangle" to MaterialShapes.PixelTriangle, "Bun" to MaterialShapes.Bun,
                "Heart" to MaterialShapes.Heart,
            )
            // Live hero: one shape at a time, swapping with a pop while it
            // slowly turns - so the shape set reads as motion, not a table.
            var heroIndex by remember { mutableIntStateOf(0) }
            val heroReduce = LocalReduceMotion.current
            if (!heroReduce) {
                LaunchedEffect(Unit) {
                    while (true) {
                        delay(Timing.REFRESH)
                        heroIndex = (heroIndex + 1) % allShapes.size
                    }
                }
            }
            val spin = if (heroReduce) null else rememberInfiniteTransition(label = "shapeSpin").animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(tween(Timing.ORBIT, easing = LinearEasing)),
                label = "shapeSpinAngle",
            )
            // Motion scheme specs are @Composable: read them outside transitionSpec.
            val heroEnter = Motion.defaultSpatial<Float>()
            val heroExit = Motion.fastSpatial<Float>()
            AnimatedContent(
                targetState = heroIndex,
                transitionSpec = {
                    (scaleIn(initialScale = 0.6f, animationSpec = heroEnter) + fadeIn()) togetherWith
                        (scaleOut(targetScale = 1.3f, animationSpec = heroExit) + fadeOut())
                },
                label = "shapeHero",
            ) { index ->
                Box(
                    Modifier
                        .size(88.dp)
                        .graphicsLayer { rotationZ = spin?.value ?: 0f }
                        .background(colors.primary, allShapes[index].second.toShape()),
                )
            }
            Text(
                allShapes[heroIndex].first,
                style = MaterialTheme.typography.titleSmall,
                color = colors.primary,
            )
            Text(
                "All ${allShapes.size} expressive shapes",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.Compact), verticalArrangement = Arrangement.spacedBy(Space.Compact)) {
                allShapes.forEachIndexed { i, (name, polygon) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier
                                .size(44.dp)
                                .background(
                                    when (i % 3) {
                                        0 -> colors.primaryContainer
                                        1 -> colors.secondaryContainer
                                        else -> colors.tertiaryContainer
                                    },
                                    polygon.toShape(),
                                ),
                        )
                        Text(name, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    }
                }
            }
       
}

@Composable
private fun ColorRolesMaterialYouSectionBackend() {
        val colors = MaterialTheme.colorScheme
            val roles = listOf(
                "primary" to colors.primary, "onPrimary" to colors.onPrimary,
                "primaryContainer" to colors.primaryContainer, "onPrimaryContainer" to colors.onPrimaryContainer,
                "inversePrimary" to colors.inversePrimary,
                "secondary" to colors.secondary, "onSecondary" to colors.onSecondary,
                "secondaryContainer" to colors.secondaryContainer, "onSecondaryContainer" to colors.onSecondaryContainer,
                "tertiary" to colors.tertiary, "onTertiary" to colors.onTertiary,
                "tertiaryContainer" to colors.tertiaryContainer, "onTertiaryContainer" to colors.onTertiaryContainer,
                "background" to colors.background, "onBackground" to colors.onBackground,
                "surface" to colors.surface, "onSurface" to colors.onSurface,
                "surfaceVariant" to colors.surfaceVariant, "onSurfaceVariant" to colors.onSurfaceVariant,
                "surfaceTint" to colors.surfaceTint,
                "inverseSurface" to colors.inverseSurface, "inverseOnSurface" to colors.inverseOnSurface,
                "error" to colors.error, "onError" to colors.onError,
                "errorContainer" to colors.errorContainer, "onErrorContainer" to colors.onErrorContainer,
                "outline" to colors.outline, "outlineVariant" to colors.outlineVariant,
                "scrim" to colors.scrim,
                "surfaceBright" to colors.surfaceBright, "surfaceDim" to colors.surfaceDim,
                "surfaceContainerLowest" to colors.surfaceContainerLowest,
                "surfaceContainerLow" to colors.surfaceContainerLow,
                "surfaceContainer" to colors.surfaceContainer,
                "surfaceContainerHigh" to colors.surfaceContainerHigh,
                "surfaceContainerHighest" to colors.surfaceContainerHighest,
                "primaryFixed" to colors.primaryFixed, "primaryFixedDim" to colors.primaryFixedDim,
                "onPrimaryFixed" to colors.onPrimaryFixed, "onPrimaryFixedVariant" to colors.onPrimaryFixedVariant,
                "secondaryFixed" to colors.secondaryFixed, "secondaryFixedDim" to colors.secondaryFixedDim,
                "onSecondaryFixed" to colors.onSecondaryFixed, "onSecondaryFixedVariant" to colors.onSecondaryFixedVariant,
                "tertiaryFixed" to colors.tertiaryFixed, "tertiaryFixedDim" to colors.tertiaryFixedDim,
                "onTertiaryFixed" to colors.onTertiaryFixed, "onTertiaryFixedVariant" to colors.onTertiaryFixedVariant,
            )
            Text(
                "${roles.size} roles from the live scheme (Material You on the device)",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.Small), verticalArrangement = Arrangement.spacedBy(Space.Small)) {
                roles.forEach { (name, color) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(22.dp).clip(CircleShape).background(color).border(Space.Hairline, colors.outlineVariant, CircleShape))
                        Spacer(Modifier.width(Space.Cozy))
                        Text(name, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
       
}

@Composable
private fun SnackbarStockSectionBackend() {
            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            SnackbarHost(hostState = snackbarHostState)
            MorphButton(onClick = {
                scope.launch { snackbarHostState.showSnackbar("Log cleared", actionLabel = "Undo") }
            }) { Text("Show snackbar") }
       
}

@Composable
private fun SwipeToDismissStockSectionBackend() {
        val colors = MaterialTheme.colorScheme
            var dismissed by remember { mutableIntStateOf(0) }
            key(dismissed) {
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { value ->
                        if (value == SwipeToDismissBoxValue.EndToStart) { dismissed++; true } else false
                    },
                )
                SwipeToDismissBox(
                    state = dismissState,
                    backgroundContent = {
                        Box(
                            Modifier.fillMaxSize().background(colors.errorContainer, TileShape).padding(horizontal = Space.Wide),
                            contentAlignment = Alignment.CenterEnd,
                        ) { Icon(painterResource(R.drawable.ic_delete), null, tint = colors.onErrorContainer) }
                    },
                    enableDismissFromStartToEnd = false,
                ) {
                    ListItem(
                        headlineContent = { Text("Swipe this row left") },
                        supportingContent = { Text("dismissed $dismissed times") },
                    )
                }
            }
       
}

@Composable
private fun IconButtonsStockSectionBackend() {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Medium)) {
                IconButton(onClick = {}) { Icon(painterResource(R.drawable.ic_add), "Add") }
                FilledIconButton(onClick = {}) { Icon(painterResource(R.drawable.ic_bolt), "Bolt") }
                FilledTonalIconButton(onClick = {}) { Icon(painterResource(R.drawable.ic_flag), "Flag") }
                OutlinedIconButton(onClick = {}) { Icon(painterResource(R.drawable.ic_more_vert), "More") }
            }
       
}

@Composable
private fun BadgesStockSectionBackend() {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Wide), verticalAlignment = Alignment.CenterVertically) {
                BadgedBox(badge = { Badge { Text("3") } }) {
                    Icon(painterResource(R.drawable.ic_bluetooth), "Bluetooth")
                }
                BadgedBox(badge = { Badge() }) {
                    Icon(painterResource(R.drawable.ic_battery_full), "Battery")
                }
                BadgedBox(badge = { Badge { Text("NEW") } }) {
                    Icon(painterResource(R.drawable.ic_bolt), "Bolt")
                }
            }
       
}

@Composable
private fun ButtonsStockSectionBackend() {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                Button(onClick = {}) { Text("Button") }
                FilledTonalButton(onClick = {}) { Text("Tonal") }
            }
            Spacer(Modifier.height(Space.Small))
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                ElevatedButton(onClick = {}) { Text("Elevated") }
                OutlinedButton(onClick = {}) { Text("Outlined") }
                TextButton(onClick = {}) { Text("Text") }
            }
       
}

@Composable
private fun DividersStockSectionBackend() {
            Text("Above the divider", style = MaterialTheme.typography.bodyMedium)
            HorizontalDivider()
            Text("Between the dividers", style = MaterialTheme.typography.bodyMedium)
            HorizontalDivider(thickness = Space.Tiny)
            Row(Modifier.height(Space.Broad), verticalAlignment = Alignment.CenterVertically) {
                Text("Left")
                VerticalDivider(Modifier.padding(horizontal = Space.Medium))
                Text("Right")
            }
       
}

@Composable
private fun ExtendedFabStockSectionBackend() {
            ExtendedFloatingActionButton(onClick = {}) {
                Icon(painterResource(R.drawable.ic_bluetooth_searching), null)
                Spacer(Modifier.width(Space.Small))
                Text("Scan")
            }
       
}

@Composable
private fun PressGrowBoxBlooSectionBackend() {
        val colors = MaterialTheme.colorScheme
            val growSource = rememberPressGrowInteraction()
            PressGrowBox(interactionSource = growSource) {
                MorphButton(onClick = {}, interactionSource = growSource) { Text("Hold to grow") }
            }
            Text(
                "The box grows toward the row while pressed, capped at BLOO's single-button ceiling.",
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant,
            )
       
}

@Composable
private fun RelativeTimeUpdateBadgeBlooSectionBackend() {
            val now = System.currentTimeMillis()
            listOf(30_000L, 5 * 60_000L, 3 * 3_600_000L, 2 * 86_400_000L).forEach { ago ->
                Text(
                    "${ago / 60_000.coerceAtLeast(1)} min old → ${relativeLabel(now, now - ago)}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            var badgeOn by remember { mutableStateOf(true) }
            UpdateBadged(visible = badgeOn) {
                MorphButton(onClick = { badgeOn = !badgeOn }) {
                    Text(if (badgeOn) "Hide update dot" else "Show update dot")
                }
            }
       
}

@Composable
private fun MeterChartBlooSectionBackend() {
            val demoSamples = remember {
                val base = System.currentTimeMillis()
                List(240) { i ->
                    val v = 20.0 + 0.4 * sin(i / 9.0)
                    val a = 2.0 + 0.6 * sin(i / 13.0 + 1)
                    Sample(
                        t = base - (240 - i) * 500L,
                        voltage = v, current = a, power = v * a,
                        dPlus = 0.6, dMinus = 0.6,
                        tempC = 31.0 + i * 0.01, wh = i * 0.003, ah = i * 0.0001,
                        protocol = 1, group = 1,
                    )
                }
            }
            MeterChartCard(samples = demoSamples)
       
}

@Composable
private fun TopBarBlooSectionBackend() {
            StudioTopBar(
                title = "Meter",
                subtitle = "Live readout",
                actions = {
                    MorphIconButton(onClick = {}, description = "Keyboard shortcuts") {
                        Icon(painterResource(R.drawable.ic_keyboard), null)
                    }
                },
            )
       
}

@Composable
private fun AccessibilityBlooSectionBackend() {
        val colors = MaterialTheme.colorScheme
            val touchExploration = rememberTouchExplorationEnabled()
            Text(
                "Touch exploration / screen reader: ${if (touchExploration) "on" else "off"}",
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                "Live from the accessibility manager - toggling TalkBack updates the app without restarting.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
       
}

@Composable
private fun BottomAppBarStockSectionBackend() {
            BottomAppBar(
                actions = {
                    MorphIconButton(onClick = {}, description = "Search") {
                        Icon(painterResource(R.drawable.ic_search), null)
                    }
                    MorphIconButton(onClick = {}, description = "More") {
                        Icon(painterResource(R.drawable.ic_more_vert), null)
                    }
                },
                floatingActionButton = {
                    FloatingActionButton(onClick = {}) {
                        Icon(painterResource(R.drawable.ic_add), null)
                    }
                },
            )
       
}

@Composable
private fun FloatingToolbarStockSectionBackend() {
            HorizontalFloatingToolbar(expanded = true) {
                MorphIconButton(onClick = {}, description = "Bold") { Text("B", fontWeight = FontWeight.Bold) }
                MorphIconButton(onClick = {}, description = "Italic") { Text("I", fontWeight = FontWeight.Bold) }
                MorphIconButton(onClick = {}, description = "Underline") { Text("U", fontWeight = FontWeight.Bold) }
            }
            Box(Modifier.height(180.dp)) {
                VerticalFloatingToolbar(expanded = true) {
                    MorphIconButton(onClick = {}, description = "Add") {
                        Icon(painterResource(R.drawable.ic_add), null)
                    }
                    MorphIconButton(onClick = {}, description = "Delete") {
                        Icon(painterResource(R.drawable.ic_delete), null)
                    }
                }
            }
       
}

@Composable
private fun FabSizesStockSectionBackend() {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Medium), verticalAlignment = Alignment.CenterVertically) {
                SmallFloatingActionButton(onClick = {}) { Icon(painterResource(R.drawable.ic_add), null) }
                FloatingActionButton(onClick = {}) { Icon(painterResource(R.drawable.ic_add), null) }
                MediumFloatingActionButton(onClick = {}) { Icon(painterResource(R.drawable.ic_add), null) }
                LargeFloatingActionButton(onClick = {}) { Icon(painterResource(R.drawable.ic_add), null) }
            }
       
}

@Composable
private fun ChipMatrixStockSectionBackend() {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.Small), verticalArrangement = Arrangement.spacedBy(Space.Small)) {
                AssistChip(onClick = {}, label = { Text("Assist") })
                ElevatedAssistChip(onClick = {}, label = { Text("Elevated assist") })
                SuggestionChip(onClick = {}, label = { Text("Suggestion") })
                ElevatedSuggestionChip(onClick = {}, label = { Text("Elevated suggestion") })
                FilterChip(selected = true, onClick = {}, label = { Text("Filter") })
                ElevatedFilterChip(selected = false, onClick = {}, label = { Text("Elevated filter") })
                InputChip(selected = true, onClick = {}, label = { Text("Input") }, trailingIcon = {
                    Icon(painterResource(R.drawable.ic_close), null, Modifier.size(18.dp))
                })
            }
       
}

@Composable
private fun TopAppBarsStockVariantsSectionBackend() {
            CenterAlignedTopAppBar(title = { Text("CenterAligned") })
            MediumTopAppBar(title = { Text("Medium") })
            LargeTopAppBar(title = { Text("Large") })
            LargeFlexibleTopAppBar(title = { Text("Large flexible") })
       
}

@Composable
private fun DrawerVariantsStockSectionBackend() {
            Box(Modifier.height(240.dp)) {
                PermanentNavigationDrawer(
                    drawerContent = {
                        PermanentDrawerSheet {
                            Text("Permanent", Modifier.padding(Space.Roomy), style = MaterialTheme.typography.titleSmall)
                            NavigationDrawerItem(label = { Text("Meter") }, selected = true, onClick = {})
                        }
                    },
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Content beside a permanent drawer", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Box(Modifier.height(240.dp)) {
                var dismissibleOpen by remember { mutableStateOf(false) }
                DismissibleNavigationDrawer(
                    drawerState = rememberDrawerState(DrawerValue.Open),
                    drawerContent = {
                        DismissibleDrawerSheet {
                            Text("Dismissible", Modifier.padding(Space.Roomy), style = MaterialTheme.typography.titleSmall)
                            NavigationDrawerItem(label = { Text("Logs") }, selected = false, onClick = {})
                        }
                    },
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Swipe the drawer away", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
       
}

@Composable
private fun TriStateDragHandleStockSectionBackend() {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small), verticalAlignment = Alignment.CenterVertically) {
                TriStateCheckbox(state = ToggleableState.On, onClick = {})
                TriStateCheckbox(state = ToggleableState.Off, onClick = {})
                TriStateCheckbox(state = ToggleableState.Indeterminate, onClick = {})
                VerticalDragHandle()
            }
       
}

@Composable
private fun SearchBarFamilyStockSectionBackend() {
            var query by remember { mutableStateOf("") }
            val inputField = @Composable {
                SearchBarDefaults.InputField(
                    query = query,
                    onQueryChange = { query = it },
                    onSearch = {},
                    expanded = false,
                    onExpandedChange = {},
                    placeholder = { Text("Search anything") },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_search), null) },
                )
            }
            DockedSearchBar(inputField = inputField, expanded = false, onExpandedChange = {}) { }
            TopSearchBar(state = rememberSearchBarState(), inputField = inputField)
       
}

@Composable
private fun LoadingIndicatorsStockSectionBackend() {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Roomy), verticalAlignment = Alignment.CenterVertically) {
                LoadingIndicator()
                LoadingIndicator(progress = { 0.65f })
                ContainedLoadingIndicator(progress = { 0.4f })
            }
       
}

@Composable
private fun SecureTextFieldStockSectionBackend() {
            val pinState = rememberTextFieldState("1234")
            SecureTextField(state = pinState, label = { Text("PIN") })
       
}

@Composable
private fun VerticalSliderStockSectionBackend() {
            val vState = remember { androidx.compose.material3.SliderState(value = 0.45f) }
            Box(Modifier.height(160.dp)) {
                VerticalSlider(state = vState, onValueChange = {})
            }
       
}

@Composable
private fun ModalWideNavigationRailStockSectionBackend() {
            Box(Modifier.height(320.dp)) {
                ModalWideNavigationRail {
                    listOf("Meter" to R.drawable.ic_bolt, "Logs" to R.drawable.ic_flag, "More" to R.drawable.ic_more_vert)
                        .forEachIndexed { i, (label, icon) ->
                            WideNavigationRailItem(
                                selected = i == 0,
                                onClick = {},
                                icon = { Icon(painterResource(icon), null) },
                                label = { Text(label) },
                                railExpanded = true,
                            )
                        }
                }
            }
       
}

@Composable
private fun BottomSheetScaffoldStockSectionBackend() {
            Box(Modifier.height(300.dp)) {
                BottomSheetScaffold(
                    sheetContent = {
                        Text("Peekable sheet content", style = MaterialTheme.typography.titleSmall)
                        Text("Drag the sheet up", style = MaterialTheme.typography.bodySmall)
                    },
                ) { padding ->
                    Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                        Text("Content behind the sheet", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
       
}

@Composable
private fun FlexibleBottomAppBarStockSectionBackend() {
            FlexibleBottomAppBar {
                MorphIconButton(onClick = {}, description = "Search") {
                    Icon(painterResource(R.drawable.ic_search), null)
                }
                Spacer(Modifier.width(Space.Small))
                Text("Flexible")
                Spacer(Modifier.weight(1f))
                MorphIconButton(onClick = {}, description = "Add") {
                    Icon(painterResource(R.drawable.ic_add), null)
                }
            }
       
}

@Composable
private fun DateRangePickerStockSectionBackend() {
            // Bounded: the picker embeds a lazy grid, which cannot measure
            // inside an unbounded scroll column.
            Box(Modifier.height(520.dp)) {
                DateRangePicker(state = rememberDateRangePickerState())
            }
       
}

@Composable
private fun SegmentedListItemsStockSectionBackend() {
            val shapes = ListItemDefaults.shapes()
            SegmentedListItem(
                onClick = {},
                shapes = shapes,
                supportingContent = { Text("Morphing list item shapes") },
            ) { Text("Segmented item") }
       
}

@Composable
private fun ExpandedSearchBarStockSectionBackend() {
            var fullSearch by remember { mutableStateOf(false) }
            MorphButton(onClick = { fullSearch = true }) { Text("Open full-screen search") }
            if (fullSearch) {
                val searchInput = @Composable {
                    SearchBarDefaults.InputField(
                        query = "",
                        onQueryChange = {},
                        onSearch = {},
                        expanded = true,
                        onExpandedChange = {},
                        placeholder = { Text("Search…") },
                        leadingIcon = { Icon(painterResource(R.drawable.ic_search), null) },
                        trailingIcon = {
                            MorphIconButton(onClick = { fullSearch = false }, description = "Close search") {
                                Icon(painterResource(R.drawable.ic_close), null)
                            }
                        },
                    )
                }
                ExpandedFullScreenSearchBar(
                    state = rememberSearchBarState(),
                    inputField = searchInput,
                    content = { },
                )
            }
       
}

@Composable
private fun DataTableBlooSectionBackend() {
            StudioTable(
                columns = listOf(TableColumn("Samples"), TableColumn("Avg V", numeric = true), TableColumn("Peak W", numeric = true)),
                rows = listOf(
                    listOf("120", "19.87", "40.1"),
                    listOf("240", "20.02", "41.8"),
                    listOf("360", "20.11", "42.3"),
                    listOf("480", "20.05", "41.9"),
                ),
            )
       
}

@Composable
private fun WizardStepperBlooSectionBackend() {
            StepIndicator(steps = listOf("Pair", "Calibrate", "Log"), current = 1)
            Spacer(Modifier.height(Space.Small))
            StepIndicator(steps = listOf("Pair", "Calibrate", "Log"), current = 2)
       
}

@Composable
private fun GaugeSparklineBlooSectionBackend() {
            Gauge(value = 0.65f, label = "Capacity")
            Sparkline(values = listOf(0.4f, 0.7f, 0.5f, 0.9f, 0.6f, 1.0f, 0.8f))
       
}

@Composable
private fun TimelineBlooSectionBackend() {
            Timeline(
                listOf(
                    TimelineEntry("Session started", "09:41", detail = "FNB58 paired over Bluetooth LE", icon = R.drawable.ic_bluetooth),
                    TimelineEntry("Logging", "09:42", detail = "65 W charger · 20.02 V at 2.0 A", icon = R.drawable.ic_bolt),
                    TimelineEntry("Export ready", "10:05", detail = "CSV saved to Downloads", icon = R.drawable.ic_download),
                    TimelineEntry("Update available", "10:12", detail = "Waiting for you", icon = R.drawable.ic_auto_awesome, done = false),
                ),
            )
       
}

@Composable
private fun CalendarHeatmapBlooSectionBackend() {
        val colors = MaterialTheme.colorScheme
            CalendarHeatmap(counts = remember { List(70) { (it * 7) % 11 } })
            Text("Cells shade by activity: from empty to the busiest day.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
       
}

@Composable
private fun ChartsBlooSectionBackend() {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Roomy), verticalAlignment = Alignment.CenterVertically) {
                DonutChart(values = listOf(3f, 2f, 1f, 1f), centerLabel = "4.2 h")
                Column(Modifier.weight(1f)) {
                    BarChart(
                        values = listOf(12f, 30f, 18f, 42f, 26f, 8f),
                        labels = listOf("M", "T", "W", "T", "F", "S"),
                    )
                }
            }
       
}

@Composable
private fun ExpandableCardBlooSectionBackend() {
            ExpandableCard(title = "Session details", initiallyExpanded = true) {
                DetailRows(listOf("Avg V" to "19.87", "Peak W" to "41.8"))
            }
            ExpandableCard(title = "Advanced options") {
                Text("Hidden until you need it.", style = MaterialTheme.typography.bodySmall)
            }
       
}

@Composable
private fun LiveIndicatorsBlooSectionBackend() {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Roomy)) {
                LiveDot(label = "Live")
                LiveDot(label = "Offline", live = false)
            }
            Waveform()
       
}

@Composable
private fun TicketSegmentedProgressBlooSectionBackend() {
            TicketCard(title = "Session pass", subtitle = "FNB Studio · 65 W charger", code = "FNB-42-1204")
            Spacer(Modifier.height(Space.Compact))
            SegmentedProgress(values = listOf(3f, 2f, 1f, 1f))
            Spacer(Modifier.height(Space.Snug))
            SegmentedProgress(values = listOf(1f, 1f), height = Space.Trim)
       
}

@Composable
private fun ComparisonTableBlooSectionBackend() {
            ComparisonTable(
                plans = listOf("Basic", "Pro"),
                rows = listOf(
                    ComparisonRow("Live readings", listOf(true, true)),
                    ComparisonRow("Unlimited logs", listOf(false, true)),
                    ComparisonRow("Cloud export", listOf(false, true)),
                ),
            )
       
}

@Composable
private fun PresenceAvatarsBlooSectionBackend() {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Medium), verticalAlignment = Alignment.CenterVertically) {
                AvatarWithPresence(name = "Adi Perets", online = true)
                AvatarWithPresence(name = "Maya Cohen", online = false)
                AvatarWithPresence(name = "Tom Levi", online = true, size = Space.Ledge)
            }
       
}

@Composable
private fun SwipeTabsBlooSectionBackend() {
            SwipeTabs(labels = listOf("Overview", "Readings", "Events"))
       
}

@Composable
private fun ChatRowsBlooSectionBackend() {
            ChatListRow(name = "Maya Cohen", snippet = "See you at the lab!", time = "12:04", unread = 3, online = true)
            ChatListRow(name = "Tom Levi", snippet = "Exported the CSV", time = "11:30", unread = 120, online = false)
            Spacer(Modifier.height(Space.Cozy))
            ReplyPreview(author = "Maya Cohen", excerpt = "See you at the lab!")
       
}

@Composable
private fun PullQuoteBlooSectionBackend() {
            PullQuote(quote = "The meter never dropped a sample in twelve hours.", author = "Adi Perets")
       
}

@Composable
private fun SearchableSettingsBlooSectionBackend() {
            SearchableSettings(
                entries = listOf(
                    SettingsEntry("Appearance", "Theme, font, color", R.drawable.ic_dark_mode),
                    SettingsEntry("Notifications", "Alerts and sounds", R.drawable.ic_flag),
                    SettingsEntry("Bluetooth", "Pair and manage meters", R.drawable.ic_bluetooth),
                    SettingsEntry("About", "Version and licenses", R.drawable.ic_science),
                ),
            )
       
}

@Composable
private fun BannerCarouselBlooSectionBackend() {
            BannerCarousel(
                items = listOf(
                    BannerItem("New: expressive components", "150 live demos in one gallery", R.drawable.ic_auto_awesome),
                    BannerItem("Adaptive everywhere", "Compact to desktop, all orientations", R.drawable.ic_smartphone),
                    BannerItem("Pair your meter", "Bluetooth LE or USB", R.drawable.ic_bluetooth),
                ),
            )
       
}

@Composable
private fun DiffBlockBlooSectionBackend() {
            DiffBlock(
                lines = listOf(
                    DiffLine(DiffKind.CONTEXT, "fun voltage(raw: Int) ="),
                    DiffLine(DiffKind.REMOVED, "    raw / 100.0"),
                    DiffLine(DiffKind.ADDED, "    raw / 1000.0  // 2.1 V"),
                ),
            )
       
}

@Composable
private fun RatingSummaryRingBlooSectionBackend() {
        val colors = MaterialTheme.colorScheme
            RatingSummary(average = 4.3f, distribution = listOf(3, 1, 2, 4, 10))
            Spacer(Modifier.height(Space.Compact))
            SegmentedRing(values = listOf(5f, 3f, 1f)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("9", style = MaterialTheme.typography.headlineSmall)
                    Text("sessions", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }
       
}

@Composable
private fun WaveDividerBlooSectionBackend() {
        val colors = MaterialTheme.colorScheme
            WaveDivider()
            WaveDivider(color = colors.tertiaryContainer)
       
}

@Composable
private fun ImagePagerBlooSectionBackend() {
            ImagePager(count = 4)
       
}

@Composable
private fun ConfettiBlooSectionBackend() {
            Confetti()
       
}

@Composable
private fun AchievementsQuestBlooSectionBackend() {
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                AchievementBadge(title = "First log", unlocked = true)
                AchievementBadge(title = "10k samples", unlocked = true, icon = R.drawable.ic_speed)
                AchievementBadge(title = "Locked", unlocked = false)
            }
            Spacer(Modifier.height(Space.Compact))
            QuestCard(level = 7, xp = 320, xpToNext = 500)
       
}

@Composable
private fun ChatSeparatorsEventsBlooSectionBackend() {
        val colors = MaterialTheme.colorScheme
            ChatSeparator("Today")
            ChatSeparator("New messages", unread = true)
            EventRow(time = "09:41", title = "Charger test", location = "Lab bench · 65 W")
            EventRow(time = "14:00", title = "Team sync", location = "Meet · 30 min", accent = colors.secondary)
       
}

@Composable
private fun ActivityRingsProgressBlooSectionBackend() {
            ActivityRings(values = listOf(0.8f, 0.45f, 0.6f, 0.3f), labels = listOf("Move", "Exercise", "Stand", "Focus"))
            Spacer(Modifier.height(Space.Compact))
            ProgressList(
                rows = listOf(
                    ProgressRow("Storage", 0.62f, "62 GB of 100"),
                    ProgressRow("Battery", 0.72f),
                    ProgressRow("This week", 0.35f, "3 of 9 sessions"),
                ),
            )
       
}

@Composable
private fun SurfaceLevelsBlooSectionBackend() {
        val colors = MaterialTheme.colorScheme
            listOf(
                "surfaceContainerLowest" to colors.surfaceContainerLowest,
                "surfaceContainerLow" to colors.surfaceContainerLow,
                "surfaceContainer" to colors.surfaceContainer,
                "surfaceContainerHigh" to colors.surfaceContainerHigh,
                "surfaceContainerHighest" to colors.surfaceContainerHighest,
                "surfaceBright" to colors.surfaceBright,
                "surfaceDim" to colors.surfaceDim,
            ).forEach { (name, color) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(36.dp, Space.Wide).clip(StudioShape.let { androidx.compose.foundation.shape.RoundedCornerShape(it.Tiny) }).background(color)
                            .border(Space.Hairline, colors.outlineVariant, androidx.compose.foundation.shape.RoundedCornerShape(StudioShape.Tiny)),
                    )
                    Spacer(Modifier.width(Space.Compact))
                    Text(name, style = MaterialTheme.typography.bodySmall)
                }
            }
       
}

@Composable
private fun MusicQueueBlooSectionBackend() {
            MusicQueue(
                nowPlaying = "Charging curve",
                artist = "FNB sessions",
                upcoming = listOf("Field notes", "Voltage theme", "Wattage"),
            )
       
}

@Composable
private fun ZoomableImageBlooSectionBackend() {
            ZoomableImage()
       
}

@Composable
private fun SpeedTestCreditsBlooSectionBackend() {
            SpeedTestCard(downloadMbps = 92.4f, uploadMbps = 18.7f, pingMs = 14)
            Spacer(Modifier.height(Space.Small))
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                CreditsChip(amount = 120)
                CreditsChip(amount = 42)
            }
       
}

@Composable
private fun SplashViewBlooSectionBackend() {
            Box(Modifier.fillMaxWidth().height(220.dp)) {
                SplashView(appName = "FNB Studio")
            }
       
}

@Composable
private fun AdBannerBlooSectionBackend() {
            AdBanner()
       
}

@Composable
private fun ContrastCheckerBlooSectionBackend() {
        val colors = MaterialTheme.colorScheme
            ContrastChecker(foreground = colors.onSurface, background = colors.surfaceContainerLow)
            Spacer(Modifier.height(Space.Small))
            ContrastChecker(foreground = colors.onErrorContainer, background = colors.errorContainer)
       
}

@Composable
private fun UnitConverterBlooSectionBackend() {
            UnitConverter(
                groups = listOf(
                    UnitGroup(
                        "Length",
                        listOf(
                            UnitOption("m", 1f),
                            UnitOption("km", 1000f),
                            UnitOption("mi", 1609.344f),
                            UnitOption("ft", 0.3048f),
                        ),
                    ),
                ),
            )
       
}

@Composable
private fun BeforeAfterSliderBlooSectionBackend() {
            BeforeAfterSlider()
       
}

@Composable
private fun RatingBreakdownBlooSectionBackend() {
            RatingBreakdown(countsByStar = mapOf(5 to 128, 4 to 42, 3 to 12, 2 to 5, 1 to 3))
       
}

@Composable
private fun VerticalTimelineBlooSectionBackend() {
            VerticalTimeline(
                steps = listOf("Order placed", "Packed", "Shipped", "Out for delivery", "Delivered"),
                currentIndex = 2,
            )
       
}

@Composable
private fun StopwatchTransferBlooSectionBackend() {
            StopwatchCard(elapsedMs = 83_420, laps = listOf(31_200L, 58_900L, 83_420L), running = true)
            Spacer(Modifier.height(Space.Small))
            TransferStatsCard(bytes = 1_536_000, bitrate = 2_500_000)
       
}

@Composable
private fun AvatarsBreadcrumbsBlooSectionBackend() {
            AvatarGroup(names = listOf("Adi Perets", "Gemini AI", "Claude Code", "Pixel User", "Extra Person"))
            Spacer(Modifier.height(Space.Compact))
            BreadcrumbBar(items = listOf("Home", "Projects", "FNB58", "Core", "Components"))
       
}

@Composable
private fun CountdownBlooSectionBackend() {
            CountdownCard(remainingMs = 90_000, label = "Flash sale ends in")
            Spacer(Modifier.height(Space.Small))
            CountdownCard(remainingMs = 0, label = "Offer")
       
}

@Composable
private fun SparkBarsFileRowBlooSectionBackend() {
            SparkBarChart(values = listOf(12f, 18f, 9f, 24f, 16f, 30f, 22f), labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"))
            Spacer(Modifier.height(Space.Compact))
            FileRow(name = "session-2026-12-23.csv", meta = "Exported 2m ago", size = "48 KB")
       
}

@Composable
private fun StackedBarBlooSectionBackend() {
        val colors = MaterialTheme.colorScheme
            StackedBar(
                segments = listOf(
                    Triple("System", 45f, colors.primary),
                    Triple("Apps", 30f, colors.secondary),
                    Triple("Media", 15f, colors.tertiary),
                    Triple("Free", 10f, colors.outline),
                ),
            )
       
}

@Composable
private fun SkeletonListBlooSectionBackend() {
            SkeletonList(rows = 3)
       
}

@Composable
private fun ReceiptBlooSectionBackend() {
            ReceiptCard(
                lines = listOf(
                    ReceiptLine("FNB58 USB Tester", 5999),
                    ReceiptLine("Cable", 1299),
                    ReceiptLine("Tax", 584),
                    ReceiptLine("Total", 7882, isTotal = true),
                ),
            )
       
}

@Composable
private fun QuotaTimeAgoBlooSectionBackend() {
        val colors = MaterialTheme.colorScheme
            QuotaBar(usedBytes = 7_500L * 1024 * 1024 * 1024, totalBytes = 10L * 1024 * 1024 * 1024)
            Spacer(Modifier.height(Space.Small))
            Text("Updated ${timeAgo(300)} · Backup ${timeAgo(86400 * 2)}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
       
}

@Composable
private fun CheckoutSummaryBlooSectionBackend() {
            CheckoutSummary(
                items = listOf("Items (2)" to "$72.98", "Shipping" to "Free", "Tax" to "$5.84"),
                total = "$78.82",
            )
       
}

@Composable
private fun SegmentedGaugeBlooSectionBackend() {
            SegmentedGauge(label = "Battery health", value = 72f, minValue = 0f, maxValue = 100f, segments = 12)
            Spacer(Modifier.height(Space.Small))
            SegmentedGauge(label = "Thermal", value = 91f, minValue = 0f, maxValue = 100f, segments = 12)
       
}

@Composable
private fun PromoCarouselBlooSectionBackend() {
            PromoCarousel(
                banners = listOf(
                    "Fast charging" to "Use a PD cable for best results.",
                    "Export sessions" to "Save CSV logs for later analysis.",
                    "New themes" to "Material 3 dynamic color adapts to your wallpaper.",
                ),
            )
       
}

@Composable
private fun OrderTrackingBlooSectionBackend() {
            OrderTracking(
                steps = buildTrackSteps(
                    listOf("Order placed", "Packed", "Shipped", "Delivered"),
                    listOf("Dec 20, 9:14 AM", "Dec 20, 4:02 PM", "Dec 21, 8:30 AM", null),
                    lastDoneIndex = 2,
                ),
            )
       
}

@Composable
private fun InvoiceBlooSectionBackend() {
            InvoiceCard(subtotalCents = 12999, taxRatePercent = 8.25f, discountCents = 1500)
       
}

@Composable
private fun BandwidthPriceBadgeBlooSectionBackend() {
            BandwidthMeter(usedMbps = 72.5f, limitMbps = 100f)
            Spacer(Modifier.height(Space.Compact))
            BandwidthMeter(usedMbps = 120f, limitMbps = 100f)
            Spacer(Modifier.height(Space.Compact))
            PriceBadge(priceCents = 7999, compareAtCents = 9999)
       
}

@Composable
private fun MiniWizardBlooSectionBackend() {
            MiniWizard()
       
}

@Composable
private fun CommentThreadBlooSectionBackend() {
            CommentThread(
                node = CommentNode(
                    "1", "Adi", "This component library is getting huge.",
                    replies = listOf(
                        CommentNode("2", "Claude", "Tests are green too."),
                        CommentNode("3", "Gemini", "Ship it."),
                    ),
                ),
            )
       
}

@Composable
private fun UptimeBarsBlooSectionBackend() {
            UptimeBars(samples = listOf(true,true,true,true,false,true,true,true,true,true,true,true,true,true,true,true,false,true,true,true,true,true,true,true,true,true,true,true,true,true))
       
}

@Composable
private fun MacroSummaryBlooSectionBackend() {
            MacroSummary(split = MacroSplit(carbs = 45f, protein = 30f, fat = 25f))
       
}

@Composable
private fun KanbanAudioBlooSectionBackend() {
            val lanes = listOf("Todo", "Doing", "Done")
            val cards = listOf("a" to "Todo", "b" to "Doing", "c" to "Todo", "d" to "Done")
            KanbanSummary(lanes = lanes, counts = laneCounts(cards, lanes))
            Spacer(Modifier.height(Space.Compact))
            AudioLevelMeter(amplitude = 0.65f, bars = 12)
       
}

@Composable
private fun BmiEtaBlooSectionBackend() {
            BmiCard(weightKg = 72f, heightCm = 178f)
            Spacer(Modifier.height(Space.Small))
            ShippingEtaCard(status = "Out for delivery", hoursRemaining = 5)
       
}

@Composable
private fun PollResultsBlooSectionBackend() {
            PollResults(question = "Favorite port?", options = listOf("USB-C" to 62, "USB-A" to 18, "Lightning" to 10))
       
}

@Composable
private fun BatteryWiFiBlooSectionBackend() {
            BatteryHealthCard(designMah = 5000, currentMah = 4320)
            Spacer(Modifier.height(Space.Small))
            WifiSignalCard(ssid = "Home Wi-Fi", dbm = -58)
       
}

@Composable
private fun SerialCsvBlooSectionBackend() {
            SerialCard(label = "Device serial", raw = "fnb58usbc20261223")
            Spacer(Modifier.height(Space.Small))
            CsvPreview(csv = "time,voltage,current\n0.1,5.01,1.2\n0.2,5.00,1.3\n0.3,4.99,1.4\n")
       
}

@Composable
private fun TierComparisonBlooSectionBackend() {
            TierComparison(tiers = listOf(
                Tier("Free", "$0", listOf("Basic charts", "1 device"), false),
                Tier("Pro", "$4/mo", listOf("All charts", "Export", "No ads"), true),
            ))
       
}

@Composable
private fun DownloadsBlooSectionBackend() {
            val states = listOf(DownloadState.DONE, DownloadState.RUNNING, DownloadState.QUEUED, DownloadState.FAILED)
            QueueSummaryCard(summary = summarizeQueue(states))
            Spacer(Modifier.height(Space.Small))
            DownloadRow(name = "firmware.bin", downloaded = 2_000_000, total = 4_000_000, state = DownloadState.RUNNING)
            DownloadRow(name = "notes.txt", downloaded = 1200, total = 1200, state = DownloadState.DONE)
       
}

@Composable
private fun PermissionSpeedTestBlooSectionBackend() {
            PermissionRationale(title = "Allow Bluetooth", reason = "Needed to connect to your FNB58 meter and read live measurements.", onAllow = {}, onDeny = {})
            Spacer(Modifier.height(Space.Small))
            SpeedTestCard(downloadMbps = 245.6f, uploadMbps = 22.3f, pingMs = 12)
       
}

@Composable
private fun ReleaseNotesLogsBlooSectionBackend() {
            ReleaseNoteCard(version = "2.1.150", notes = listOf("More components", "More tests", "Better gallery"))
            Spacer(Modifier.height(Space.Small))
            val logs = listOf("DEBUG" to "scan started", "INFO" to "device found", "WARN" to "slow response", "ERROR" to "timeout")
            LogList(lines = filterLogs(logs, "INFO"))
       
}

@Composable
private fun RetryConnectivityBlooSectionBackend() {
            RetryCard(attempt = 2, maxAttempts = 5)
            Spacer(Modifier.height(Space.Small))
            ConnectivityBanner(state = ConnState.DEGRADED)
       
}

@Composable
private fun ValidationVersionBumpBlooSectionBackend() {
            LoginValidationCard(email = "adi@example.com", password = "short")
            Spacer(Modifier.height(Space.Small))
            VersionBumpRow(oldCode = 153, newCode = 154)
            Spacer(Modifier.height(Space.Snug))
            VersionBumpRow(oldCode = 140, newCode = 154)
       
}

@Composable
private fun SeverityBannersBlooSectionBackend() {
            SeverityBanner(code = 200, message = "All systems nominal")
            Spacer(Modifier.height(Space.Small))
            SeverityBanner(code = 429, message = "Rate limit approaching")
            Spacer(Modifier.height(Space.Small))
            SeverityBanner(code = 503, message = "Upstream service unavailable")
       
}

@Composable
private fun StorageAgendaBlooSectionBackend() {
            StorageBreakdown(slices = listOf(StorageSlice("Photos", 3_500_000_000L), StorageSlice("Apps", 2_000_000_000L), StorageSlice("System", 1_500_000_000L)))
            Spacer(Modifier.height(Space.Small))
            AgendaCard(items = listOf("Intro" to 10, "Demo" to 45, "Q&A" to 20))
       
}

@Composable
private fun CycleEtaBlooSectionBackend() {
            CycleEtaCard(cycles = 180, remainingBytes = 12_000_000, bytesPerSecond = 1_500_000)
       
}

@Composable
private fun AgendaBlooSectionBackend() {
            AgendaList(events = listOf(AgendaEvent("09:00", "Standup", "Meet"), AgendaEvent("11:30", "Design review", "Room 2"), AgendaEvent("14:00", "Ship FNB Studio")))
       
}

@Composable
private fun RecentStatusTonesBlooSectionBackend() {
            RecentSearches(items = listOf("USB-C cable", "usb-c cable", "PD meter", "FNB58"))
            Spacer(Modifier.height(Space.Small))
            StatusToneRow(statuses = listOf("Paid", "Pending", "Offline", "Draft"))
       
}

@Composable
private fun RiskSplitBlooSectionBackend() {
            RiskCard(value = 62)
            Spacer(Modifier.height(Space.Small))
            SplitBillCard(totalCents = 1000, people = 3)
       
}

@Composable
private fun PromoCompatibilityBlooSectionBackend() {
            PromoCompatCard(promo = "SAVE-SUMMER", required = setOf("USB", "BLE", "NFC"), available = setOf("ble", "usb"))
       
}

@Composable
private fun WeightedChecklistBlooSectionBackend() {
            WeightedChecklist(items = listOf(WeightedItem(3, true), WeightedItem(2, false), WeightedItem(1, true)), labels = listOf("Design", "Tests", "Docs"))
       
}

@Composable
private fun TipPassFailBlooSectionBackend() {
            TipCard(billCents = 8500, tipPercent = 18, people = 3)
            Spacer(Modifier.height(Space.Small))
            PassFailCard(score = 82, threshold = 70)
       
}

@Composable
private fun FilesAvailabilityBlooSectionBackend() {
            FileKindCard(names = listOf("photo.jpg", "demo.mp4", "spec.pdf", "app.apk"))
            Spacer(Modifier.height(Space.Small))
            AvailabilityCard(slots = listOf(true, false, true, true, false))
       
}

@Composable
private fun DistanceBlooSectionBackend() {
            DistanceCard(km = 10f)
       
}

@Composable
private fun LoanSlugBlooSectionBackend() {
            LoanCard(principalCents = 1_000_000, annualRatePercent = 6.5f, months = 36)
            Spacer(Modifier.height(Space.Small))
            SlugCard(input = "FNB Studio: The Ultimate Gallery!")
       
}

@Composable
private fun StockAgeSpeedBlooSectionBackend() {
            StockCard(name = "FNB58 USB Tester", onHand = 3, reorderPoint = 5)
            Spacer(Modifier.height(Space.Small))
            AgeSpeedCard(birthYear = 1996, nowYear = 2026, bytesPerSecond = 12_500_000)
       
}

@Composable
private fun RomanTempBlooSectionBackend() {
            RomanCard(number = 2026)
            Spacer(Modifier.height(Space.Small))
            TempCard(celsius = 22.5f)
       
}

@Composable
private fun IdPaceBlooSectionBackend() {
            IdCard(id = "txn_1234567890abcdef1234567890")
            Spacer(Modifier.height(Space.Small))
            PaceCard(distanceKm = 5.0f, durationMinutes = 26)
       
}

@Composable
private fun SavingsHttpBlooSectionBackend() {
            SavingsCard(originalCents = 12999, saleCents = 9999)
            Spacer(Modifier.height(Space.Small))
            HttpStatusCard(codes = listOf(200, 404, 503))
       
}

@Composable
private fun FuelDataCapBlooSectionBackend() {
            FuelCard(distanceKm = 120f, kmPerLiter = 14.5f, priceCentsPerLiter = 459)
            Spacer(Modifier.height(Space.Small))
            DataCapCard(usedMb = 7200, capMb = 10000)
       
}

@Composable
private fun PriorityNamesBlooSectionBackend() {
            PriorityPresetCard(priorities = listOf(1,2,3,4), presets = listOf(30, 60, 90))
            Spacer(Modifier.height(Space.Small))
            NameColorCard(names = listOf("Adi", "Maya", "Tom", "Dana"))
       
}

@Composable
private fun ShippingWeightBlooSectionBackend() {
            ShippingWeightCard(actualKg = 1.2f, l = 30f, w = 20f, h = 10f)
       
}

@Composable
private fun DiscountReadingBlooSectionBackend() {
            DiscountLadderCard(originalCents = 10000, discounts = listOf(20, 10))
            Spacer(Modifier.height(Space.Small))
            ReadingFilenameCard(currentPage = 120, totalPages = 350, filename = "My Report (final).pdf", offsetMinutes = -480)
       
}

@Composable
private fun CurveRenewalBlooSectionBackend() {
            CurveCard(score = 88, curve = 7)
            Spacer(Modifier.height(Space.Small))
            RenewalDiffCard(nowDay = 100, renewalDay = 114, old = listOf("v1", "v2", "v3"), new = listOf("v2", "v3", "v4"))
       
}

@Composable
private fun UrlHeadroomBlooSectionBackend() {
            UrlHeadroomCard(url = "https://github.com/ServerReset/FNB-Studio/releases/latest", used = 82, capacity = 100)
       
}

@Composable
private fun CostPerDayBulkBlooSectionBackend() {
            CostPerDayCard(totalCents = 12000, days = 30)
            Spacer(Modifier.height(Space.Small))
            BulkCard(prices = listOf("Small" to 299, "Large" to 199, "Family" to 249))
       
}

@Composable
private fun ShelfProgressBlooSectionBackend() {
            ShelfCard(donePages = listOf(100, 50, 0), totalPages = listOf(100, 200, 300), weights = listOf(500, 700, 300))
       
}

@Composable
private fun GymVolumeBlooSectionBackend() {
            GymCard(sets = 5, reps = 8, weightKg = 60f)
       
}

@Composable
private fun EntropyRsvpBlooSectionBackend() {
            EntropyRsvpCard(password = "Abcdefgh1!", responses = listOf("yes", "yes", "no", "maybe"))
       
}

@Composable
private fun UnitPriceEtaBlooSectionBackend() {
            UnitEtaCard(priceCents = 599, grams = 350, done = 40, total = 100, ratePerDay = 8f)
       
}

@Composable
private fun LeaseGroceryBlooSectionBackend() {
            LeaseCard(allowed = 12000, driven = 12350, centsPerMile = 25)
            Spacer(Modifier.height(Space.Small))
            GroceryCard(subtotalCents = 8450, taxPercent = 8.75f)
       
}

@Composable
private fun WaterScoreSizeBlooSectionBackend() {
            WaterScoreCard(mlDrunk = 1500, goalMl = 2500, home = 3, away = 2)
            Spacer(Modifier.height(Space.Small))
            SizeCard(bytes = 1_536_000)
       
}

@Composable
private fun OccupancyBatteryEtaBlooSectionBackend() {
            OccupancyCard(occupied = 87, capacity = 100)
            Spacer(Modifier.height(Space.Small))
            BatteryEtaCard(percent = 42, drainPerHour = 12f)
       
}

@Composable
private fun IsbnCouponTrackingBlooSectionBackend() {
            IsbnCouponCard(first9 = "030640615", code = "SAVE20")
            Spacer(Modifier.height(Space.Small))
            TrackingStepCard(current = 2, total = 4)
       
}

@Composable
private fun HrZoneBlooSectionBackend() {
            HrZoneCard(bpm = 152, maxHr = 190)
       
}

@Composable
private fun RoiWpmBlooSectionBackend() {
            RoiWpmCard(gainCents = 15000, costCents = 10000, words = 900, minutes = 4f)
       
}

@Composable
private fun MimeGuessBlooSectionBackend() {
            MimeCard(names = listOf("photo.png", "report.pdf", "song.mp3", "data.csv"))
       
}

@Composable
private fun LtvBlooSectionBackend() {
            LtvMajorityCard(loanCents = 32000000, valueCents = 40000000)
       
}

@Composable
private fun OverlapVolumeBlooSectionBackend() {
            OverlapVolumeCard(startA = 9, durA = 3, startB = 10, durB = 4, l = 30f, w = 20f, h = 15f)
       
}

@Composable
private fun ReadabilityMajorityBlooSectionBackend() {
            ReadabilityCard(words = 120, sentences = 8, syllables = 160, votes = listOf(12, 45, 30))
       
}

@Composable
private fun RateLimitBlooSectionBackend() {
            RateLimitCard(used = 820, limit = 1000)
       
}

@Composable
private fun EmailComfortBlooSectionBackend() {
            EmailComfortCard(email = "adi.perets@example.com", celsius = 22f)
       
}

@Composable
private fun BurnRateSeatBlooSectionBackend() {
            BurnSeatCard(spentCents = 45000, daysElapsed = 15, row = 2, col = 5)
       
}

@Composable
private fun RmBlooSectionBackend() {
            OneRmCard(weightKg = 80f, reps = 5)
       
}

@Composable
private fun ChargeWaitlistBlooSectionBackend() {
            ChargeWaitCard(currentPercent = 35, targetPercent = 80, percentPerHour = 25f, signups = 42, capacity = 30)
       
}

@Composable
private fun GpaInterestBlooSectionBackend() {
            GpaInterestCard(points = listOf(4f, 3.5f, 3f), credits = listOf(3, 4, 2), principalCents = 100000, rate = 5f, years = 3)
       
}

@Composable
private fun UsernameColorBlooSectionBackend() {
            UsernameColorCard(name = "Adi_1", hex = "#3366CC")
            Spacer(Modifier.height(Space.Small))
            UsernameColorCard(name = "1 bad", hex = "#3366CC")
       
}

@Composable
private fun CategorySumsBlooSectionBackend() {
            CategorySumCard(items = listOf("Gear" to 1200, "Food" to 800, "Gear" to 300))
       
}

@Composable
private fun RecipeCarbonBlooSectionBackend() {
            RecipeCarbonCard(amount = 200f, from = 2, to = 5, distanceKm = 12f, mode = "car")
       
}

@Composable
private fun LatencyChunksBlooSectionBackend() {
            LatencyChunksCard(ms = 42, totalBytes = 5_000_000, chunkBytes = 1024 * 1024)
       
}

@Composable
private fun SolarMilestonesBlooSectionBackend() {
            SolarMilestoneCard(solarKwh = 12f, usedKwh = 9f, done = 7, total = 10)
       
}

@Composable
private fun InitialsBlooSectionBackend() {
            InitialsCard(emails = listOf("adi.perets@example.com", "admin@example.com", "x@y.com"))
       
}

@Composable
private fun SubjectStepsBlooSectionBackend() {
            SubjectStepsCard(subject = "Re: Fwd: RE: Project update", steps = 8432, goal = 10000)
       
}

@Composable
private fun ParkingSplitBlooSectionBackend() {
            ParkingSplitCard(minutes = 95, centsPerHour = 600, balanceCents = 250000, monthlyRatePercent = 0.4f, paymentCents = 3500)
       
}

@Composable
private fun DedupeNameBlooSectionBackend() {
            DedupeCard(name = "report.pdf", existing = listOf("report.pdf", "report (2).pdf"))
       
}

@Composable
private fun ChipsTagsSectionBackend() {
        var chipIndex by remember { mutableIntStateOf(0) }
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                listOf("QC2", "QC3", "FCP").forEachIndexed { i, label ->
                    FilterChip(
                        selected = chipIndex == i,
                        onClick = { chipIndex = i },
                        label = { Text(label) },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                AssistChip(onClick = {}, label = { Text("Assist") })
                InfoTag("Live", R.drawable.ic_flash_on)
                InfoTag("USB", R.drawable.ic_usb)
            }
        
}

@Composable
private fun ShortNavigationBarStockSectionBackend() {
        var navBarIndex by remember { mutableIntStateOf(0) }
            ShortNavigationBar {
                listOf("Meter" to R.drawable.ic_bolt, "Logs" to R.drawable.ic_flag, "More" to R.drawable.ic_more_vert)
                    .forEachIndexed { i, (label, icon) ->
                        ShortNavigationBarItem(
                            selected = navBarIndex == i,
                            onClick = { navBarIndex = i },
                            icon = { Icon(painterResource(icon), null) },
                            label = { Text(label) },
                        )
                    }
            }
        
}

@Composable
private fun TagEditorBlooSectionBackend() {
        val colors = MaterialTheme.colorScheme
        var tagList by remember { mutableStateOf(listOf("usb", "ble")) }
            TagEditor(tags = tagList, onTagsChange = { tagList = it })
            Text(
                tagList.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        
}

@Composable
private fun RatingBlooSectionBackend() {
        val colors = MaterialTheme.colorScheme
        var rating by remember { mutableIntStateOf(3) }
            RatingStars(rating = rating, onRatingChange = { rating = it })
            Text("$rating of 5", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        
}

@Composable
private fun MapPopupBlooSectionBackend() {
        val colors = MaterialTheme.colorScheme
        var mapSelected by remember { mutableStateOf<String?>(null) }
            val places = remember {
                listOf(
                    MapMarker("home", "Home", -120f, -80f),
                    MapMarker("work", "Work", 160f, 40f),
                    MapMarker("park", "Park", 40f, -180f),
                )
            }
            StudioMap(
                markers = places,
                selectedId = mapSelected,
                onMarkerClick = { mapSelected = if (mapSelected == it.id) null else it.id },
                popup = { marker ->
                    androidx.compose.material3.Surface(
                        shape = MaterialTheme.shapes.largeIncreased,
                        color = colors.surfaceContainerHigh,
                        tonalElevation = Space.Cozy,
                    ) {
                        Row(
                            Modifier.padding(Space.Trim),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(marker.label, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "%.0f, %.0f".format(marker.x, marker.y),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            MorphIconButton(onClick = { mapSelected = null }, description = "Close") {
                                Icon(painterResource(R.drawable.ic_close), null)
                            }
                        }
                    }
                },
            )
            Text(
                "Drag to pan, pinch or use the glass controls to zoom, tap a marker for the popup. Drawn procedurally - no map SDK.",
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant,
            )
        
}

@Composable
private fun DateNavigatorBlooSectionBackend() {
        var navDate by remember { mutableStateOf("2026-12-23") }
            DateNavigator(isoDate = navDate, onDateChange = { navDate = it })
        
}

@Composable
private fun NumberPadSwatchesBlooSectionBackend() {
        val colors = MaterialTheme.colorScheme
        var padPin by remember { mutableStateOf("") }
        var swatch by remember { mutableIntStateOf(0) }
            Text(
                if (padPin.isEmpty()) "Enter a PIN" else "PIN: " + "•".repeat(padPin.length),
                style = MaterialTheme.typography.titleMedium,
            )
            NumberPad(
                onDigit = { padPin = appendDigit(padPin, it, 6) },
                onBackspace = { padPin = backspace(padPin) },
            )
            Spacer(Modifier.height(Space.Small))
            ColorSwatchPicker(
                colors = listOf(colors.primary, colors.secondary, colors.tertiary, colors.error, colors.primaryContainer, colors.secondaryContainer, colors.tertiaryContainer, colors.inversePrimary),
                selected = swatch,
                onSelect = { swatch = it },
            )
        
}

@Composable
private fun LanguageRowsBlooSectionBackend() {
        var languageIndex by remember { mutableIntStateOf(0) }
            listOf("English" to "English", "עברית" to "Hebrew", "Español" to "Spanish").forEachIndexed { index, (label, native) ->
                LanguageRow(language = label, nativeName = native, selected = languageIndex == index, onSelect = { languageIndex = index })
            }
        
}

@Composable
private fun InlineEditBlooSectionBackend() {
        var editedName by remember { mutableStateOf("FNB58") }
            InlineEditRow(label = "Meter name", value = editedName, onValueChange = { editedName = it })
        
}

@Composable
private fun EmojiPickerBlooSectionBackend() {
        var emojiSel by remember { mutableStateOf<String?>(null) }
            EmojiPicker(
                emojis = listOf("😀", "😂", "🥹", "😍", "🤔", "😎", "🥳", "😴", "🔥", "⚡", "💡", "✅"),
                selected = emojiSel,
                onSelect = { emojiSel = it },
            )
        
}

@Composable
private fun VerticalStepperContentsBlooSectionBackend() {
        var tocActive by remember { mutableIntStateOf(1) }
            VerticalStepper(
                steps = listOf("Pair the meter", "Calibrate", "Start logging"),
                current = 1,
                details = listOf("Done in 12 s", "Takes a minute", null),
            )
            Spacer(Modifier.height(Space.Compact))
            TableOfContents(
                entries = listOf("Overview", "Readings", "Sessions", "Settings"),
                active = tocActive,
                onSelect = { tocActive = it },
            )
        
}

@Composable
private fun WeekStripHabitsBlooSectionBackend() {
        var weekSel by remember { mutableStateOf("2026-12-23") }
        var habitDone by remember { mutableStateOf(setOf(0, 1, 3)) }
            WeekStrip(
                isoDate = "2026-12-23",
                selected = weekSel,
                onSelect = { weekSel = it },
                dotted = setOf("2026-12-23", "2026-12-25"),
            )
            Spacer(Modifier.height(Space.Cozy))
            HabitRow(name = "Drink water", done = habitDone, onToggle = { d ->
                habitDone = if (d in habitDone) habitDone - d else habitDone + d
            })
            HabitRow(name = "Walk", done = setOf(2, 4), onToggle = {})
        
}

@Composable
private fun MonthCalendarBlooSectionBackend() {
        var calSel by remember { mutableIntStateOf(23) }
            CalendarMonth(
                year = 2026,
                month = 12,
                selected = calSel,
                onSelect = { calSel = it },
                dotted = setOf(23, 25, 31),
            )
        
}

@Composable
private fun CompassBatteryBlooSectionBackend() {
        var heading by remember { mutableFloatStateOf(30f) }
        var batteryLevel by remember { mutableFloatStateOf(0.72f) }
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Roomy), verticalAlignment = Alignment.CenterVertically) {
                Compass(heading = heading)
                Column {
                    BatteryChip(level = batteryLevel, charging = true)
                    Spacer(Modifier.height(Space.Small))
                    SignalBars(rssi = -62)
                    Spacer(Modifier.height(Space.Small))
                    Slider(value = heading / 360f, onValueChange = { heading = it * 360f })
                    Slider(value = batteryLevel, onValueChange = { batteryLevel = it })
                }
            }
        
}

@Composable
private fun ReorderableListBlooSectionBackend() {
        val colors = MaterialTheme.colorScheme
        var order by remember { mutableStateOf(listOf("Pair meter", "Calibrate", "Log session", "Export")) }
            ReorderableList(
                items = order,
                onMove = { from, to -> order = moveItem(order, from, to) },
            )
            Text(
                order.joinToString(" → "),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        
}

@Composable
private fun SignaturePadBlooSectionBackend() {
        val colors = MaterialTheme.colorScheme
        var signed by remember { mutableStateOf(false) }
            SignaturePad(onChanged = { signed = it })
            Text(
                if (signed) "Signed" else "Not signed yet",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        
}

@Composable
private fun SurveyBlooSectionBackend() {
        var survey by remember { mutableStateOf<Int?>(null) }
            SurveyOptions(
                question = "How do you use the gallery?",
                options = listOf("Browsing components", "Copying code", "Testing on a device"),
                selected = survey,
                onSelect = { survey = it },
            )
        
}

@Composable
private fun TrimBarBlooSectionBackend() {
        var trimStart by remember { mutableFloatStateOf(6f) }
        var trimEnd by remember { mutableFloatStateOf(42f) }
            TrimBar(start = trimStart, end = trimEnd, duration = 60f, onRangeChange = { a, b -> trimStart = a; trimEnd = b })
        
}

@Composable
private fun HueSliderWeatherStripBlooSectionBackend() {
        var hue by remember { mutableFloatStateOf(210f) }
            HueSlider(hue = hue, onHueChange = { hue = it })
            Spacer(Modifier.height(Space.Small))
            WeatherHourlyStrip(
                hours = listOf(
                    Triple("9 AM", R.drawable.ic_bolt, 14),
                    Triple("10 AM", R.drawable.ic_bolt, 16),
                    Triple("11 AM", R.drawable.ic_auto_awesome, 18),
                    Triple("12 PM", R.drawable.ic_auto_awesome, 19),
                    Triple("1 PM", R.drawable.ic_bolt, 18),
                ),
            )
        
}

@Composable
private fun FieldsBlooSectionBackend() {
        var currencyText by remember { mutableStateOf("") }
        var phoneText by remember { mutableStateOf("") }
        var passwordText2 by remember { mutableStateOf("") }
            CurrencyField(value = currencyText, onValueChange = { currencyText = it })
            Spacer(Modifier.height(Space.Small))
            PhoneField(value = phoneText, onValueChange = { phoneText = it })
            Spacer(Modifier.height(Space.Small))
            PasswordField(value = passwordText2, onValueChange = { passwordText2 = it })
        
}

@Composable
private fun SelectionListBlooSectionBackend() {
        var selectedItems by remember { mutableStateOf(setOf(1)) }
            SelectionList(
                items = listOf("Session 42", "Session 41", "Session 40", "Session 39"),
                selected = selectedItems,
                onSelectionChange = { selectedItems = it },
            )
        
}

@Composable
private fun SortableTableBlooSectionBackend() {
        var sortCol by remember { mutableIntStateOf(0) }
        var sortDirection by remember { mutableStateOf(SortDir.ASC) }
            val base = listOf("Pixel" to "USB-C", "Galaxy" to "USB-C", "iPhone" to "Lightning", "Laptop" to "USB-C PD")
            val sorted = when (sortCol) {
                0 -> sortRows(base, sortDirection) { it.first }
                else -> sortRows(base, sortDirection) { it.second }
            }
            SortableTable(
                headers = "Device" to "Port",
                rows = sorted,
                sortColumn = sortCol,
                sortDir = sortDirection,
                onSort = { col, dir -> sortCol = col; sortDirection = dir },
            )
        
}

@Composable
private fun SwatchesSegmentsBlooSectionBackend() {
        val colors = MaterialTheme.colorScheme
        var swatchSel by remember { mutableIntStateOf(0) }
            val swatches = Art.Swatches
            SwatchRow(colors = swatches, selected = swatchSel, onSelect = { swatchSel = it })
            Spacer(Modifier.height(Space.Compact))
            SegmentedProgress(
                segments = listOf(
                    45f to colors.primary,
                    30f to colors.secondary,
                    15f to colors.tertiary,
                    10f to colors.error,
                ),
            )
            Spacer(Modifier.height(Space.Cozy))
            Text("Storage split", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        
}

@Composable
private fun TagsBlooSectionBackend() {
        var demoTags by remember { mutableStateOf(listOf("USB-C", "PD", "Fast")) }
            TagRow(tags = demoTags, onRemove = { t -> demoTags = demoTags.filterNot { it.equals(t, ignoreCase = true) } })
            Spacer(Modifier.height(Space.Small))
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                TextButton(onClick = { demoTags = normalizeTags(demoTags + "USB-C") }) { Text("+ USB-C") }
                TextButton(onClick = { demoTags = normalizeTags(demoTags + "QC3") }) { Text("+ QC3") }
                TextButton(onClick = { demoTags = emptyList() }) { Text("Clear") }
            }
        
}

@Composable
private fun PasswordStrengthBlooSectionBackend() {
        var pw by remember { mutableStateOf("") }
            PasswordStrengthField(value = pw, onValueChange = { pw = it })
        
}

@Composable
private fun RatingInputBlooSectionBackend() {
        var stars by remember { mutableIntStateOf(4) }
            RatingInput(value = stars, onValueChange = { stars = it })
        
}

@Composable
private fun AddressFormBlooSectionBackend() {
        var addr by remember { mutableStateOf(AddressInput("", "", "", "")) }
            AddressForm(address = addr, onAddressChange = { addr = it })
        
}

@Composable
private fun MaskedInputsBlooSectionBackend() {
        var pin by remember { mutableStateOf("") }
        var ssn by remember { mutableStateOf("") }
            MaskedInputs(pin = pin, onPinChange = { pin = it }, ssn = ssn, onSsnChange = { ssn = it })
        
}

@Composable
private fun SettingsMatrixBlooSectionBackend() {
        var settingsRows by remember { mutableStateOf(listOf(Triple("Notifications", "Alerts and sounds", true), Triple("Auto backup", "Daily at 2:00 AM", false), Triple("Analytics", "Share anonymous usage", false))) }
            SettingsMatrix(rows = settingsRows, onToggle = { i, v -> settingsRows = settingsRows.toMutableList().also { it[i] = it[i].copy(third = v) } })
        
}

@Composable
private fun SeatPickerBlooSectionBackend() {
        var seatState by remember { mutableStateOf(mapOf("A2" to SeatState.TAKEN, "B3" to SeatState.TAKEN, "C1" to SeatState.SELECTED)) }
            SeatPicker(rows = 3, cols = 6, state = seatState, onToggle = { id -> seatState = toggleSeat(seatState, id) })
        
}

@Composable
private fun HeatmapFlagsBlooSectionBackend() {
        var flags by remember { mutableStateOf(listOf("New dashboard" to true, "Beta charts" to false, "Verbose logs" to false)) }
            CalendarHeatmap(values = List(35) { (it * 3) % 11 }, maxValue = 10)
            Spacer(Modifier.height(Space.Compact))
            FeatureFlags(flags = flags, onToggle = { i, v -> flags = flags.toMutableList().also { it[i] = it[i].copy(second = v) } })
        
}

@Composable
private fun TimeSlotsBlooSectionBackend() {
        val colors = MaterialTheme.colorScheme
        var slotHour by remember { mutableIntStateOf(12) }
            TimeSlotRow(selectedHour = slotHour, onSelect = { slotHour = it })
            Spacer(Modifier.height(Space.Cozy))
            Text("Selected: ${slotHour}:00", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        
}

@Composable
private fun FabsTapTheFabToCyclePairRecordStopSectionBackend(g: GalleryState) {
    val hazeState = LocalGlassHazeState.current
    var glassOn by g::glassOn
    var fabState by g::fabState
    var checked by g::checked
            SettingSwitchRow(
                icon = R.drawable.ic_flash_on, title = "Liquid glass",
                subtitle = "Applies to both FABs below", checked = glassOn,
                onCheckedChange = { glassOn = it },
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Roomy)) {
                PrimaryFab(
                    primary = PrimaryAction(
                        icon = listOf(R.drawable.ic_bluetooth_searching, R.drawable.ic_fiber_manual_record, R.drawable.ic_stop)[fabState],
                        label = listOf("Pair", "Record", "Stop")[fabState],
                        onClick = { fabState = (fabState + 1) % 3 },
                    ),
                    glassFab = glassOn,
                    hazeState = if (glassOn) hazeState else null,
                )
                ExtendedFab(
                    primary = PrimaryAction(
                        icon = R.drawable.ic_fiber_manual_record, label = "Start logging",
                        onClick = { fabState = (fabState + 1) % 3 },
                    ),
                    glass = glassOn,
                    hazeState = if (glassOn) hazeState else null,
                )
            }
        
}

@Composable
private fun SwitchesSliderSectionBackend(g: GalleryState, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    var switchA by g::switchA
    var switchB by g::switchB
    var volts by g::volts
    var checked by g::checked
            SettingSwitchRow(
                icon = R.drawable.ic_thermostat, title = "Temperature tint",
                subtitle = "Value colors follow the gradient", checked = switchA,
                onCheckedChange = { switchA = it },
            )
            SettingSwitchRow(
                icon = R.drawable.ic_flash_on, title = "Haptics",
                subtitle = null, checked = switchB,
                onCheckedChange = { switchB = it },
            )
            Text("VOLTAGE  ${volts.toInt()} V", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            AnimatedSlider(
                value = volts, onValueChange = { volts = it },
                valueRange = 0f..50f, steps = 49,
                modifier = Modifier.fillMaxWidth(),
            )
            SliderEnds("0 V", "50 V")
        
}

@Composable
private fun TextFieldSectionBackend(g: GalleryState, modifier: Modifier) {
    var text by g::text
            StudioTextField(
                value = text, onValueChange = { text = it },
                label = "Device name", placeholder = "FNB58-XXXXXX",
                modifier = Modifier.fillMaxWidth(),
            )
        
}

@Composable
private fun SegmentedPressgrowthgroupSectionBackend(g: GalleryState) {
    val colors = MaterialTheme.colorScheme
    var seg by g::seg
    var checked by g::checked
            PressGrowthGroup(Modifier.fillMaxWidth(), wrap = false, collapseTogether = true) {
                listOf("Day", "Week", "Month").forEachIndexed { i, label ->
                    toggleItem(
                        checked = seg == i,
                        label = label,
                        onSelect = { seg = i },
                        weight = 1f,
                    )
                }
            }
            Text("Selected: ${listOf("Day", "Week", "Month")[seg]}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        
}

@Composable
private fun SplitButtonMenuSectionBackend(g: GalleryState) {
    val colors = MaterialTheme.colorScheme
    var text by g::text
    var splitResult by g::splitResult
    var menuOpen by g::menuOpen
            Box {
                SplitButtonLayout(
                    leadingButton = {
                        SplitButtonDefaults.LeadingButton(onClick = { splitResult = "Pair tapped" }) {
                            Text("Pair")
                        }
                    },
                    trailingButton = {
                        SplitButtonDefaults.TrailingButton(onClick = { menuOpen = true }) {
                            Icon(painterResource(R.drawable.ic_expand_more), null, Modifier.size(Space.Wide))
                        }
                    },
                )
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("USB meters") },
                        onClick = { splitResult = "USB meters"; menuOpen = false },
                    )
                    DropdownMenuItem(
                        text = { Text("Demo meter") },
                        onClick = { splitResult = "Demo meter"; menuOpen = false },
                    )
                }
            }
            Text(splitResult, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        
}

@Composable
private fun TabsStockInPageSubNavigationSectionBackend(g: GalleryState) {
    val colors = MaterialTheme.colorScheme
    var text by g::text
    var tabIndex by g::tabIndex
            TabRow(selectedTabIndex = tabIndex) {
                listOf("Overview", "Readings", "Events").forEachIndexed { i, label ->
                    Tab(
                        selected = tabIndex == i,
                        onClick = { tabIndex = i },
                        text = { Text(label) },
                    )
                }
            }
            Text("Tab ${tabIndex + 1} of 3", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        
}

@Composable
private fun RangeSliderStockSectionBackend(g: GalleryState, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    var range by g::range
            Text("Range ${range.start.toInt()}–${range.endInclusive.toInt()} V", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            RangeSlider(
                value = range,
                onValueChange = { range = it },
                valueRange = 0f..50f,
                steps = 49,
                modifier = Modifier.fillMaxWidth(),
            )
        
}

@Composable
private fun DialogSheetSectionBackend(g: GalleryState) {
    val colors = MaterialTheme.colorScheme
    var showDialog by g::showDialog
    var showSheet by g::showSheet
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                MorphButton(onClick = { showDialog = true }) { Text("Open dialog") }
                MorphButton(
                    onClick = { showSheet = true },
                    containerColor = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ) { Text("Open sheet") }
            }
        
}

@Composable
private fun SelectionStockCheckboxRadioSectionBackend(g: GalleryState) {
    var checked by g::checked
    var radio by g::radio
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = checked, onCheckedChange = { checked = it })
                Text("Sync on connect", style = MaterialTheme.typography.bodyMedium)
            }
            listOf("USB", "Bluetooth LE", "Demo").forEachIndexed { i, label ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = radio == i, onClick = { radio = i })
                    Text(label, style = MaterialTheme.typography.bodyMedium)
                }
            }
        
}

@Composable
private fun ToastAppToaststateSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
            MorphButton(onClick = { onToast("Gallery toast — fired live") }) { Text("Fire toast") }
        
}

@Composable
private fun FabMenuCustomPatternSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    val hazeState = LocalGlassHazeState.current
    var glassOn by g::glassOn
    var fabMenuOpen by g::fabMenuOpen
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomEnd) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(Space.Medium),
                ) {
                    if (fabMenuOpen) {
                        MorphIconButton(onClick = { onToast("USB meters") }, description = "USB meters", filled = true) {
                            Icon(painterResource(R.drawable.ic_usb), null)
                        }
                        MorphIconButton(onClick = { onToast("Demo meter") }, description = "Demo meter", filled = true) {
                            Icon(painterResource(R.drawable.ic_flash_on), null)
                        }
                    }
                    ExtendedFab(
                        primary = PrimaryAction(
                            icon = R.drawable.ic_flash_on,
                            label = if (fabMenuOpen) "Close" else "Actions",
                            onClick = { fabMenuOpen = !fabMenuOpen },
                        ),
                        glass = glassOn,
                        hazeState = if (glassOn) hazeState else null,
                    )
                }
            }
        
}

@Composable
private fun StandaloneMenuSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var text by g::text
    var standaloneMenu by g::standaloneMenu
            Box {
                MorphButton(
                    onClick = { standaloneMenu = true },
                    containerColor = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ) { Text("Open menu") }
                DropdownMenu(expanded = standaloneMenu, onDismissRequest = { standaloneMenu = false }) {
                    DropdownMenuItem(
                        text = { Text("Export CSV") },
                        leadingIcon = { Icon(painterResource(R.drawable.ic_download), null) },
                        onClick = { onToast("Export CSV"); standaloneMenu = false },
                    )
                    DropdownMenuItem(
                        text = { Text("Share…") },
                        leadingIcon = { Icon(painterResource(R.drawable.ic_arrow_forward), null) },
                        onClick = { onToast("Share"); standaloneMenu = false },
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("Delete", color = colors.error) },
                        leadingIcon = { Icon(painterResource(R.drawable.ic_delete), null, tint = colors.error) },
                        onClick = { onToast("Delete"); standaloneMenu = false },
                    )
                }
            }
        
}

@Composable
private fun NavigationDrawerStockSectionBackend(g: GalleryState) {
    var showDrawer by g::showDrawer
            MorphButton(onClick = { showDrawer = true }) { Text("Open drawer") }
        
}

@Composable
private fun ListItemsAnimatedDeleteSectionBackend(g: GalleryState, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    var listRows by g::listRows
            val items = listRows
            val displayed = rememberDisplayedItems(items)
            displayed.forEach { row ->
                key(row) {
                    val leaving = row !in items
                    val alpha by animateFloatAsState(if (leaving) 0f else 1f, label = "rowAlpha")
                    ListItem(
                        headlineContent = { Text(row) },
                        leadingContent = { Icon(painterResource(R.drawable.ic_usb), null) },
                        trailingContent = {
                            MorphIconButton(
                                onClick = { listRows = listRows - row },
                                description = "Remove $row",
                                enabled = !leaving,
                            ) { Icon(painterResource(R.drawable.ic_close), null) }
                        },
                        modifier = Modifier.fillMaxWidth().graphicsLayer { this.alpha = alpha },
                    )
                }
            }
            if (items.size < 4) {
                MorphButton(
                    onClick = { listRows = listRows + "Charger ${('A'.code + listRows.size).toChar()}" },
                    containerColor = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ) { Text("Add row") }
            }
        
}

@Composable
private fun RollingNumberRevealTextSectionBackend(g: GalleryState) {
    val colors = MaterialTheme.colorScheme
    var text by g::text
    var rollCount by g::rollCount
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.Roomy)) {
                RollingNumber(
                    value = rollCount.toString(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onSurface,
                )
                MorphButton(onClick = { rollCount += 37 }) { Text("+37") }
            }
            RevealText("Reveal text enters line by line, once per claim.")
        
}

@Composable
private fun GlassCardShellSectionBackend(g: GalleryState, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
            GlassCardShell(
                shape = TileShape,
                containerColor = colors.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(Space.Roomy), verticalArrangement = Arrangement.spacedBy(Space.Snug)) {
                    Text("Glass card shell", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Settings and Lab cards share this shell. Material always - liquid glass stays on the bar and FAB.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        
}

@Composable
private fun AppBarsStockSectionBackend(g: GalleryState) {
    var text by g::text
            var appBarMenu by remember { mutableStateOf(false) }
            TopAppBar(
                title = { Text("FNB Studio") },
                navigationIcon = {
                    IconButton(onClick = {}) { Icon(painterResource(R.drawable.ic_arrow_back), "Back") }
                },
                actions = {
                    IconButton(onClick = {}) { Icon(painterResource(R.drawable.ic_search), "Search") }
                    Box {
                        IconButton(onClick = { appBarMenu = true }) { Icon(painterResource(R.drawable.ic_more_vert), "More") }
                        DropdownMenu(expanded = appBarMenu, onDismissRequest = { appBarMenu = false }) {
                            DropdownMenuItem(text = { Text("Export logs") }, onClick = { appBarMenu = false })
                            DropdownMenuItem(text = { Text("Settings") }, onClick = { appBarMenu = false })
                        }
                    }
                },
                windowInsets = WindowInsets(0, 0, 0, 0),
            )
            CenterAlignedTopAppBar(
                title = { Text("Center aligned") },
                windowInsets = WindowInsets(0, 0, 0, 0),
            )
            BottomAppBar(
                actions = {
                    IconButton(onClick = {}) { Icon(painterResource(R.drawable.ic_flag), "Flag") }
                },
                floatingActionButton = {
                    FloatingActionButton(onClick = {}) { Icon(painterResource(R.drawable.ic_add), "Add") }
                },
                windowInsets = WindowInsets(0, 0, 0, 0),
            )
        
}

@Composable
private fun SearchBarStockSectionBackend(g: GalleryState, modifier: Modifier) {
    var text by g::text
            val searchState = rememberSearchBarState()
            val searchText = rememberTextFieldState()
            val scope = rememberCoroutineScope()
            SearchBar(
                state = searchState,
                inputField = {
                    SearchBarDefaults.InputField(
                        textFieldState = searchText,
                        searchBarState = searchState,
                        onSearch = { scope.launch { searchState.animateToCollapsed() } },
                        placeholder = { Text("Search components") },
                        leadingIcon = { Icon(painterResource(R.drawable.ic_search), null) },
                    )
                },
            )
            if (searchState.currentValue != SearchBarValue.Collapsed) {
                ExpandedFullScreenSearchBar(
                    state = searchState,
                    inputField = {
                        SearchBarDefaults.InputField(
                            textFieldState = searchText,
                            searchBarState = searchState,
                            onSearch = { scope.launch { searchState.animateToCollapsed() } },
                            placeholder = { Text("Search components") },
                            leadingIcon = { Icon(painterResource(R.drawable.ic_search), null) },
                        )
                    },
                ) {
                    val q = searchText.text.toString()
                    listOf("Buttons", "Progress", "Tabs", "Snackbar", "Tooltip")
                        .filter { it.contains(q, ignoreCase = true) }
                        .forEach { name ->
                            ListItem(
                                headlineContent = { Text(name) },
                                modifier = Modifier.clickable { scope.launch { searchState.animateToCollapsed() } },
                            )
                        }
                }
            }
        
}

@Composable
private fun ToggleButtonGroupExpressiveSectionBackend(g: GalleryState) {
    var checked by g::checked
    var toggleA by g::toggleA
    var toggleB by g::toggleB
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                ToggleButton(
                    checked = toggleA,
                    onCheckedChange = { toggleA = it },
                    icon = { Icon(painterResource(R.drawable.ic_bluetooth), null) },
                ) { Text("Pair") }
                ToggleButton(
                    checked = toggleB,
                    onCheckedChange = { toggleB = it },
                    icon = { Icon(painterResource(R.drawable.ic_fiber_manual_record), null) },
                ) { Text("Record") }
            }
        
}

@Composable
private fun ExposedDropdownStockSectionBackend(g: GalleryState, modifier: Modifier) {
    var text by g::text
    var dropdownOpen by g::dropdownOpen
    var dropdownValue by g::dropdownValue
            ExposedDropdownMenuBox(
                expanded = dropdownOpen,
                onExpandedChange = { dropdownOpen = it },
            ) {
                OutlinedTextField(
                    value = dropdownValue,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tester model") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownOpen) },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth(),
                )
                ExposedDropdownMenu(
                    expanded = dropdownOpen,
                    onDismissRequest = { dropdownOpen = false },
                ) {
                    listOf("FNB58", "FNB48", "FNB48S", "FNB38").forEach { model ->
                        DropdownMenuItem(
                            text = { Text(model) },
                            onClick = { dropdownValue = model; dropdownOpen = false },
                        )
                    }
                }
            }
        
}

@Composable
private fun DialogVariantsStockSectionBackend(g: GalleryState) {
    var showSheet by g::showSheet
    var showStockDialog by g::showStockDialog
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Medium)) {
                MorphButton(onClick = { showStockDialog = true }) { Text("Stock AlertDialog") }
                MorphButton(onClick = { showSheet = true }) { Text("Modal sheet") }
            }
        
}

@Composable
private fun RichTooltipStockSectionBackend(g: GalleryState) {
    var text by g::text
            TooltipBox(
                positionProvider = TooltipDefaults.rememberRichTooltipPositionProvider(),
                tooltip = {
                    RichTooltip(title = { Text("Rich tooltip") }) {
                        Text("Rich tooltips carry a title and body text, shown on long-press.")
                    }
                },
                state = rememberTooltipState(),
            ) {
                MorphButton(onClick = {}) { Text("Long-press me") }
            }
        
}

@Composable
private fun SegmentedButtonsStockSectionBackend(g: GalleryState) {
    var checked by g::checked
    var segSingle by g::segSingle
    var segMulti by g::segMulti
            SingleChoiceSegmentedButtonRow {
                listOf("Day", "Week", "Month").forEachIndexed { i, label ->
                    SegmentedButton(
                        selected = segSingle == i,
                        onClick = { segSingle = i },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = 3),
                        label = { Text(label) },
                    )
                }
            }
            Spacer(Modifier.height(Space.Small))
            MultiChoiceSegmentedButtonRow {
                listOf("Bold", "Italic").forEachIndexed { i, label ->
                    SegmentedButton(
                        checked = i in segMulti,
                        onCheckedChange = { on -> segMulti = if (on) segMulti + i else segMulti - i },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = 2),
                        label = { Text(label) },
                    )
                }
            }
        
}

@Composable
private fun ChipsStockMoreSectionBackend(g: GalleryState, modifier: Modifier) {
    var inputSelected by g::inputSelected
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                SuggestionChip(onClick = {}, label = { Text("Suggestion") })
                InputChip(
                    selected = inputSelected,
                    onClick = { inputSelected = !inputSelected },
                    label = { Text("Input chip") },
                    avatar = {
                        Icon(
                            painterResource(R.drawable.ic_bluetooth), null,
                            modifier = Modifier.size(InputChipDefaults.AvatarSize),
                        )
                    },
                    trailingIcon = {
                        Icon(
                            painterResource(R.drawable.ic_more_vert), null,
                            modifier = Modifier.size(InputChipDefaults.IconSize),
                        )
                    },
                )
            }
        
}

@Composable
private fun ProgressStockSectionBackend(g: GalleryState, modifier: Modifier) {
            LinearProgressIndicator(progress = 0.6f, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(Space.Small))
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Medium)) {
                CircularProgressIndicator(progress = 0.6f)
                CircularProgressIndicator()
            }
        
}

@Composable
private fun NavigationRailStockSectionBackend(g: GalleryState, modifier: Modifier) {
    var railIndex by g::railIndex
            NavigationRail(modifier = Modifier.height(200.dp)) {
                NavigationRailItem(
                    selected = railIndex == 0,
                    onClick = { railIndex = 0 },
                    icon = { Icon(painterResource(R.drawable.ic_bolt), null) },
                    label = { Text("Meter") },
                )
                NavigationRailItem(
                    selected = railIndex == 1,
                    onClick = { railIndex = 1 },
                    icon = { Icon(painterResource(R.drawable.ic_flag), null) },
                    label = { Text("Logs") },
                )
                NavigationRailItem(
                    selected = railIndex == 2,
                    onClick = { railIndex = 2 },
                    icon = { Icon(painterResource(R.drawable.ic_more_vert), null) },
                    label = { Text("More") },
                )
            }
        
}

@Composable
private fun CardsStockSectionBackend(g: GalleryState, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(Space.Roomy)) {
                    Text("Card", style = MaterialTheme.typography.titleMedium)
                    Text("Base filled surface", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                }
            }
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(Space.Roomy)) {
                    Text("ElevatedCard", style = MaterialTheme.typography.titleMedium)
                    Text("Shadowed surface", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                }
            }
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(Space.Roomy)) {
                    Text("OutlinedCard", style = MaterialTheme.typography.titleMedium)
                    Text("Bordered surface", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                }
            }
        
}

@Composable
private fun BasicAlertDialogStockSectionBackend(g: GalleryState) {
    var showBasicDialog by g::showBasicDialog
            MorphButton(onClick = { showBasicDialog = true }) { Text("BasicAlertDialog") }
        
}

@Composable
private fun LegibleTextOnGlassBlooSectionBackend(g: GalleryState, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    var text by g::text
            Text(
                "The contrast guard retunes text tone for the backdrop band. Same source color, raw vs guarded:",
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant,
            )
            val backdrop = colors.primaryContainer
            CompositionLocalProvider(LocalBackdropBand provides bandOf(backdrop)) {
                Surface(shape = TileShape, color = backdrop, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(Space.Trim), verticalArrangement = Arrangement.spacedBy(Space.Snug)) {
                        Text("raw 55% alpha", color = colors.onPrimaryContainer.copy(alpha = 0.55f))
                        Text("guarded 55% alpha", color = colors.onPrimaryContainer.copy(alpha = 0.55f).legible())
                    }
                }
            }
        
}

@Composable
private fun KeyboardShortcutsBlooSectionBackend(g: GalleryState) {
    val colors = MaterialTheme.colorScheme
    var showShortcuts by g::showShortcuts
            Text(
                "Alt+1..4 switch tabs · Ctrl+P pair · Ctrl+L log · Ctrl+/ help · Esc back",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            MorphButton(onClick = { showShortcuts = true }) { Text("Open shortcuts dialog") }
        
}

@Composable
private fun MotionEntranceBlooSectionBackend(g: GalleryState, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    var entranceCycle by g::entranceCycle
            Column(verticalArrangement = Arrangement.spacedBy(Space.Small)) {
                repeat(4) { i ->
                    Surface(
                        shape = TileShape,
                        color = colors.secondaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .fadeSlideEntrance(
                                delayMillis = i * 70L,
                                entranceKey = "gallery-entrance-$i-$entranceCycle",
                            ),
                    ) {
                        Text(
                            "Entrance ${i + 1}",
                            Modifier.padding(Space.Medium),
                            color = colors.onSecondaryContainer,
                        )
                    }
                }
            }
            MorphButton(onClick = { entranceCycle++ }) { Text("Replay entrance") }
        
}

@Composable
private fun TiltBlooSectionBackend(g: GalleryState, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
            val tilt = rememberTilt(active = true)
            fun fmt(v: Float) = "%.2f".format(v)
            CompositionLocalProvider(LocalTilt provides tilt) {
                Surface(shape = TileShape, color = colors.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(Space.Trim), horizontalArrangement = Arrangement.spacedBy(Space.Roomy), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(Space.Vast)
                                .graphicsLayer {
                                    rotationX = -tilt.y * 12f
                                    rotationY = tilt.x * 12f
                                    cameraDistance = 12f * density
                                }
                                .background(colors.primary, TileShape),
                        )
                        Column {
                            Text("Tilt the device", style = MaterialTheme.typography.titleSmall)
                            Text("tilt  x ${fmt(tilt.x)}  y ${fmt(tilt.y)}", style = MaterialTheme.typography.bodySmall)
                            Text("hold  x ${fmt(tilt.holdX)}  y ${fmt(tilt.holdY)}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "sheen ${fmt(sheenCentre(tilt.holdX, tilt.holdY))} · strength ${fmt(sheenStrength(glintStrength(tilt.x, tilt.y)))}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            Text(
                "Reads the accelerometer while the app is on screen; on the emulator rotate the virtual device.",
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant,
            )
        
}

@Composable
private fun ToastsPileBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var expiry by g::expiry
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                MorphButton(onClick = { repeat(3) { onToast("Pile toast ${it + 1}") } }) { Text("Fire 3 toasts") }
                MorphButton(
                    onClick = { onToast("Tap the pile to fan · hold to pause · long-press to copy") },
                    containerColor = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ) { Text("Tip toast") }
            }
            Text(
                "The real ToastHost pile: tap fans it out, holding pauses expiry, long-press copies.",
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant,
            )
        
}

@Composable
private fun DeviceSheetBlooSectionBackend(g: GalleryState) {
    val colors = MaterialTheme.colorScheme
    var showDeviceSheet by g::showDeviceSheet
            val fakeDevices = remember {
                MeterUiState(
                    scan = ScanState(
                        scanning = false,
                        devices = listOf(
                            DiscoveredDevice("AA:BB:CC:DD:EE:01", "FNB58", -52, isFnb = true),
                            DiscoveredDevice("AA:BB:CC:DD:EE:02", "FNB48P", -67, isFnb = true),
                            DiscoveredDevice("11:22:33:44:55:66", "Headphones", -81, isFnb = false),
                        ),
                    ),
                )
            }
            MorphButton(onClick = { showDeviceSheet = true }) { Text("Open device sheet") }
            Text(
                "The real pairing sheet with a fake scan list - it asks for Nearby devices permission first, exactly like the app.",
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant,
            )
        
}

@Composable
private fun LiquidGlassSurfaceBlooSectionBackend(g: GalleryState, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(TileShape)
                    .background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(colors.primary, colors.tertiary, colors.secondary),
                        ),
                    ),
            ) {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(StudioShape.Large),
                    modifier = Modifier.padding(18.dp).fillMaxWidth().height(52.dp),
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Liquid glass · liquid = true", style = MaterialTheme.typography.labelLarge)
                    }
                }
                LiquidGlassSurface(
                    shape = RoundedCornerShape(StudioShape.Large),
                    liquid = false,
                    modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 84.dp).fillMaxWidth().height(Space.Broad),
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Liquid glass · flat fallback", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            Text(
                "The same surface the bar pill and FAB use: refraction when the device can, flat tint with the BLOO rim otherwise.",
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant,
            )
        
}

@Composable
private fun IconButtonMatrixStockSectionBackend(g: GalleryState) {
    var checked by g::checked
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {}) { Icon(painterResource(R.drawable.ic_flag), null) }
                FilledIconButton(onClick = {}) { Icon(painterResource(R.drawable.ic_flag), null) }
                FilledTonalIconButton(onClick = {}) { Icon(painterResource(R.drawable.ic_flag), null) }
                OutlinedIconButton(onClick = {}) { Icon(painterResource(R.drawable.ic_flag), null) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small), verticalAlignment = Alignment.CenterVertically) {
                var t1 by remember { mutableStateOf(true) }
                var t2 by remember { mutableStateOf(false) }
                var t3 by remember { mutableStateOf(true) }
                IconToggleButton(checked = t1, onCheckedChange = { t1 = it }) { Icon(painterResource(R.drawable.ic_flag), null) }
                FilledIconToggleButton(checked = t2, onCheckedChange = { t2 = it }) { Icon(painterResource(R.drawable.ic_flag), null) }
                FilledTonalIconToggleButton(checked = t3, onCheckedChange = { t3 = it }) { Icon(painterResource(R.drawable.ic_flag), null) }
                OutlinedIconToggleButton(checked = t2, onCheckedChange = { t2 = it }) { Icon(painterResource(R.drawable.ic_flag), null) }
            }
        
}

@Composable
private fun ToggleButtonsStockSectionBackend(g: GalleryState) {
    var checked by g::checked
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                var c1 by remember { mutableStateOf(true) }
                var c2 by remember { mutableStateOf(false) }
                var c3 by remember { mutableStateOf(true) }
                FilledTonalToggleButton(checked = c1, onCheckedChange = { c1 = it }) { Text("Tonal") }
                ElevatedToggleButton(checked = c2, onCheckedChange = { c2 = it }) { Text("Elevated") }
                OutlinedToggleButton(checked = c3, onCheckedChange = { c3 = it }) { Text("Outlined") }
            }
        
}

@Composable
private fun TabsStockVariantsSectionBackend(g: GalleryState) {
    var text by g::text
            var tabA by remember { mutableIntStateOf(0) }
            PrimaryTabRow(selectedTabIndex = tabA) {
                listOf("Overview", "Readings", "Events").forEachIndexed { i, label ->
                    Tab(selected = tabA == i, onClick = { tabA = i }, text = { Text(label) })
                }
            }
            var tabB by remember { mutableIntStateOf(0) }
            SecondaryTabRow(selectedTabIndex = tabB) {
                listOf("Day", "Week", "Month").forEachIndexed { i, label ->
                    Tab(selected = tabB == i, onClick = { tabB = i }, text = { Text(label) })
                }
            }
            var tabC by remember { mutableIntStateOf(0) }
            ScrollableTabRow(selectedTabIndex = tabC, edgePadding = Space.Small) {
                listOf("One", "Two", "Three", "Four", "Five", "Six").forEachIndexed { i, label ->
                    LeadingIconTab(
                        selected = tabC == i,
                        onClick = { tabC = i },
                        text = { Text(label) },
                        icon = { Icon(painterResource(R.drawable.ic_flag), null, Modifier.size(18.dp)) },
                    )
                }
            }
        
}

@Composable
private fun TextFieldsStockSectionBackend(g: GalleryState, modifier: Modifier) {
    var text by g::text
            var tf1 by remember { mutableStateOf("Filled") }
            var tf2 by remember { mutableStateOf("Outlined") }
            TextField(value = tf1, onValueChange = { tf1 = it }, label = { Text("Filled text field") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = tf2, onValueChange = { tf2 = it }, label = { Text("Outlined text field") }, modifier = Modifier.fillMaxWidth())
        
}

@Composable
private fun MenuItemVariantsStockSectionBackend(g: GalleryState) {
    var text by g::text
    var checked by g::checked
            Box {
                var menuOpen by remember { mutableStateOf(false) }
                MorphButton(onClick = { menuOpen = true }) { Text("Open grouped menu") }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    val itemShapes = MenuItemShapes(MaterialTheme.shapes.extraSmall, MaterialTheme.shapes.small)
                    DropdownMenuGroup(shapes = MenuGroupShapes(MaterialTheme.shapes.medium, MaterialTheme.shapes.small)) {
                        SelectableDropdownMenuItem(text = { Text("Selectable") }, onClick = { menuOpen = false }, selected = true, shapes = itemShapes)
                        CheckableDropdownMenuItem(text = { Text("Checkable") }, onCheckedChange = { menuOpen = false }, checked = true, shapes = itemShapes)
                    }
                    DropdownMenuItem(text = { Text("Plain item") }, onClick = { menuOpen = false })
                }
            }
        
}

@Composable
private fun ScrollableTabRowsStockSectionBackend(g: GalleryState) {
    var text by g::text
            var t1 by remember { mutableIntStateOf(0) }
            PrimaryScrollableTabRow(selectedTabIndex = t1) {
                listOf("Alpha", "Beta", "Gamma", "Delta", "Epsilon").forEachIndexed { i, label ->
                    Tab(selected = t1 == i, onClick = { t1 = i }, text = { Text(label) })
                }
            }
            var t2 by remember { mutableIntStateOf(0) }
            SecondaryScrollableTabRow(selectedTabIndex = t2) {
                listOf("One", "Two", "Three", "Four", "Five").forEachIndexed { i, label ->
                    Tab(selected = t2 == i, onClick = { t2 = i }, text = { Text(label) })
                }
            }
        
}

@Composable
private fun FabMenuToggleStockExpressiveSectionBackend(g: GalleryState) {
    var text by g::text
    var checked by g::checked
            var fabMenuOpen by remember { mutableStateOf(false) }
            FloatingActionButtonMenu(
                expanded = fabMenuOpen,
                button = {
                    FloatingActionButton(onClick = { fabMenuOpen = !fabMenuOpen }) {
                        Icon(painterResource(R.drawable.ic_add), null)
                    }
                },
            ) {
                FloatingActionButtonMenuItem(
                    onClick = { fabMenuOpen = false },
                    text = { Text("Action one") },
                    icon = { Icon(painterResource(R.drawable.ic_flag), null) },
                )
                FloatingActionButtonMenuItem(
                    onClick = { fabMenuOpen = false },
                    text = { Text("Action two") },
                    icon = { Icon(painterResource(R.drawable.ic_bolt), null) },
                )
            }
            var fabToggle by remember { mutableStateOf(false) }
            ToggleFloatingActionButton(checked = fabToggle, onCheckedChange = { fabToggle = it }) {
                Icon(
                    painterResource(if (fabToggle) R.drawable.ic_stop else R.drawable.ic_fiber_manual_record),
                    null,
                )
            }
        
}

@Composable
private fun ScrimStockSectionBackend(g: GalleryState, modifier: Modifier) {
            Box(Modifier.height(120.dp).fillMaxWidth()) {
                Scrim(
                    contentDescription = "Dismiss",
                    modifier = Modifier.fillMaxSize(),
                    onClick = {},
                )
            }
        
}

@Composable
private fun AppBarRowColumnExpressiveSectionBackend(g: GalleryState) {
    var checked by g::checked
            var pinned by remember { mutableStateOf(true) }
            AppBarRow {
                clickableItem(
                    onClick = {},
                    icon = { Icon(painterResource(R.drawable.ic_search), null) },
                    label = "Search",
                )
                toggleableItem(
                    checked = pinned,
                    onCheckedChange = { pinned = it },
                    icon = { Icon(painterResource(R.drawable.ic_flag), null) },
                    label = "Pin",
                )
                customItem(
                    appbarContent = { Text("Custom") },
                    menuContent = { Text("Custom item in the overflow") },
                )
            }
            AppBarColumn {
                clickableItem(
                    onClick = {},
                    icon = { Icon(painterResource(R.drawable.ic_bolt), null) },
                    label = "Measure",
                )
                clickableItem(
                    onClick = {},
                    icon = { Icon(painterResource(R.drawable.ic_flag), null) },
                    label = "Log",
                )
            }
        
}

@Composable
private fun EmptyErrorStatesBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
            EmptyState(
                icon = R.drawable.ic_flag,
                title = "No logs yet",
                message = "Sessions you save appear here. Pair a meter to record one.",
                actionLabel = "Pair a meter",
                onAction = { onToast("Pair tapped") },
            )
            ErrorState(
                title = "Meter disconnected",
                message = "The last reading could not be fetched.",
                onRetry = { onToast("Retry tapped") },
            )
        
}

@Composable
private fun SettingsGroupBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var switchA by g::switchA
    var checked by g::checked
            SettingsGroup(title = "Preferences") {
                SettingRow(icon = R.drawable.ic_bluetooth, title = "Auto-connect", subtitle = "Reconnect to the last meter", trailing = {
                    Switch(checked = switchA, onCheckedChange = { switchA = it })
                })
                HorizontalDivider()
                SettingRow(icon = R.drawable.ic_bolt, title = "High-rate sampling", subtitle = "10 Hz while logging")
                HorizontalDivider()
                SettingRow(icon = R.drawable.ic_dark_mode, title = "Theme", subtitle = "Follow the system", onClick = { onToast("Theme tapped") }, trailing = {
                    Icon(painterResource(R.drawable.ic_chevron_right), null, Modifier.size(18.dp), tint = colors.onSurfaceVariant)
                })
            }
        
}

@Composable
private fun ChatBubblesBlooSectionBackend(g: GalleryState) {
    var text by g::text
            MessageBubble(text = "Paired with FNB58 over Bluetooth LE.", mine = false, time = "09:41")
            MessageBubble(text = "Logging the 65 W charger now.", mine = true, time = "09:42")
            MessageBubble(text = "It held 20.02 V at 2.0 A for ten minutes.", mine = false, time = "09:44")
        
}

@Composable
private fun NoticesBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    var text by g::text
            InlineNotice(text = "Bluetooth permissions are granted.", tone = NoticeTone.INFO)
            InlineNotice(title = "Saved", text = "Your session was exported.", tone = NoticeTone.SUCCESS)
            InlineNotice(title = "Low signal", text = "Move closer to the meter.", tone = NoticeTone.WARNING, actionLabel = "Retry", onAction = { onToast("Retry") })
            InlineNotice(text = "The meter disconnected.", tone = NoticeTone.ERROR)
        
}

@Composable
private fun StatCardsBlooSectionBackend(g: GalleryState, modifier: Modifier) {
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small), modifier = Modifier.fillMaxWidth()) {
                StatCard("Power", "40.1", unit = "W", delta = 0.12f, footnote = "vs last hour", modifier = Modifier.weight(1f))
                StatCard("Temp", "36.5", unit = "°C", delta = -0.04f, deltaGood = false, footnote = "cooling", modifier = Modifier.weight(1f))
            }
        
}

@Composable
private fun QuantityStepperBlooSectionBackend(g: GalleryState) {
    val colors = MaterialTheme.colorScheme
    var quantity by g::quantity
            QuantityStepper(value = quantity, onValueChange = { quantity = it }, min = 1, max = 10)
            Text("Groups to log: $quantity", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        
}

@Composable
private fun PinInputBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
            PinInput(length = 6, onComplete = { onToast("PIN entered") })
        
}

@Composable
private fun MediaPlayerBlooSectionBackend(g: GalleryState) {
    var playing by g::playing
            MediaPlayerBar(
                title = "Charging session",
                artist = "FNB58 · 65 W charger",
                playing = playing,
                onPlayPause = { playing = !playing },
                progress = 0.42f,
            )
        
}

@Composable
private fun OnboardingPagerBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
            OnboardingPager(
                pages = listOf(
                    OnboardingPage("Pair your meter", "Wake the FNB tester and pick it from the scan."),
                    OnboardingPage("Watch the numbers", "Voltage, current and power update live."),
                    OnboardingPage("Keep the session", "Logs are saved on your phone and export as CSV."),
                ),
                onDone = { onToast("Onboarding done") },
            )
        
}

@Composable
private fun CodeBlockBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
            CodeBlock(
                code = """
                    fun greet(name: String) =
                        "hello, " + name
                """,
                caption = "Kotlin",
                onCopy = { onToast("Copied") },
            )
        
}

@Composable
private fun AvatarHeaderBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
            AvatarHeader(name = "Adi Perets", subtitle = "Pixel 9 · 2 devices paired") {
                MorphIconButton(onClick = { onToast("Profile") }, description = "Profile") {
                    Icon(painterResource(R.drawable.ic_settings), null)
                }
            }
        
}

@Composable
private fun AvatarStackFileRowBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
            AvatarStack(names = listOf("Adi Perets", "Maya Cohen", "Tom Levi", "Ron Katz", "Dana Bar"))
            FileRow(name = "session-2026-12-18.csv", sizeText = "12.4 KB · CSV", onRemove = { onToast("Removed") })
        
}

@Composable
private fun DetailRowsBreadcrumbsBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
            Breadcrumbs(items = listOf("Logs", "December", "Session 42"), onItemClick = { onToast("Crumb $it") })
            Spacer(Modifier.height(Space.Small))
            DetailRows(
                listOf(
                    "Device" to "FNB58",
                    "Transport" to "Bluetooth LE",
                    "Samples" to "1,204",
                    "Duration" to "12m 08s",
                ),
            )
        
}

@Composable
private fun ChecklistBlooSectionBackend(g: GalleryState) {
    var text by g::text
    var checked by g::checked
    var checks by g::checks
            listOf("Wake the meter", "Unplug the PC cable", "Pair in the app").forEachIndexed { i, label ->
                ChecklistRow(
                    text = label,
                    checked = i in checks,
                    onCheckedChange = { on ->
                        checks = if (on) checks + i else checks - i
                    },
                )
            }
        
}

@Composable
private fun PasswordChatInputBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    var chatText by g::chatText
    var passwordText by g::passwordText
            PasswordStrength(password = passwordText, onPasswordChange = { passwordText = it })
            Spacer(Modifier.height(Space.Compact))
            ChatInputBar(
                value = chatText,
                onValueChange = { chatText = it },
                onSend = { onToast("Sent: $chatText"); chatText = "" },
            )
        
}

@Composable
private fun FeedRowsBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    var quantity by g::quantity
            NotificationRow(title = "Meter connected", body = "FNB58 is streaming again.", time = "now", icon = R.drawable.ic_bluetooth)
            HorizontalDivider()
            NotificationRow(title = "Update available", body = "2.1.122 is ready to install.", time = "2h", unread = false, icon = R.drawable.ic_auto_awesome, onDismiss = { onToast("Dismissed") })
            HorizontalDivider()
            ProductRow(title = "USB-C power meter", subtitle = "FNB58 · in stock", price = "$49", trailing = {
                QuantityStepper(value = quantity, onValueChange = { quantity = it }, min = 1, max = 10)
            })
            Spacer(Modifier.height(Space.Small))
            ProfileStats(listOf("128" to "Sessions", "42 h" to "Logged", "7" to "Devices"))
        
}

@Composable
private fun PollBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
            val votes = listOf(12, 5, 3)
            val fractions = pollFractions(votes)
            listOf("USB-C", "Bluetooth LE", "Both").forEachIndexed { index, label ->
                PollOption(label = label, fraction = fractions[index], selected = index == 0, onClick = { onToast(label) })
            }
        
}

@Composable
private fun CommandPaletteBlooSectionBackend(g: GalleryState) {
    var paletteOpen by g::paletteOpen
            Row(verticalAlignment = Alignment.CenterVertically) {
                MorphButton(onClick = { paletteOpen = true }) { Text("Open palette") }
                Spacer(Modifier.width(Space.Compact))
                KeyCapRow(listOf("Ctrl", "K"))
            }
        
}

@Composable
private fun PlansOrderBlooSectionBackend(g: GalleryState, modifier: Modifier, onToast: (String) -> Unit) {
    var quantity by g::quantity
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small), modifier = Modifier.fillMaxWidth()) {
                PlanCard(
                    title = "Basic",
                    price = "$0",
                    period = "/ forever",
                    features = listOf("Live readings", "One meter"),
                    onChoose = { onToast("Basic") },
                    modifier = Modifier.weight(1f),
                )
                PlanCard(
                    title = "Pro",
                    price = "$4",
                    period = "/ month",
                    features = listOf("Everything in Basic", "Unlimited logs", "Cloud export"),
                    onChoose = { onToast("Pro") },
                    highlighted = true,
                    modifier = Modifier.weight(1f),
                )
            }
            OrderSummary(
                lines = listOf(
                    OrderLine("USB-C power meter", 4_900, quantity = 1),
                    OrderLine("USB-C cable 2 m", 1_200, quantity = 2),
                ),
                taxCents = 731,
            )
        
}

@Composable
private fun SignInPermissionBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
            SignInForm(onSubmit = { _, _ -> onToast("Signed in") }, onForgot = { onToast("Forgot") })
            Spacer(Modifier.height(Space.Medium))
            PermissionCard(
                title = "Nearby devices",
                message = "Required to find and talk to your FNB meter over Bluetooth LE.",
                onAllow = { onToast("Allowed") },
                onDeny = { onToast("Denied") },
            )
        
}

@Composable
private fun TimerCarouselBlooSectionBackend(g: GalleryState, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    var timerRunning by g::timerRunning
    var page by g::page
            TimerDisplay(running = timerRunning, onToggle = { timerRunning = !timerRunning })
            Spacer(Modifier.height(Space.Medium))
            CardCarousel(count = 3) { page ->
                Surface(shape = MaterialTheme.shapes.largeIncreased, color = colors.surfaceContainerHigh, modifier = Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Card ${page + 1}", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        
}

@Composable
private fun HoldToConfirmSuccessBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var checkedIn by g::checkedIn
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Roomy), verticalAlignment = Alignment.CenterVertically) {
                HoldToConfirmButton(label = "Deleted", onConfirm = { checkedIn = true; onToast("Confirmed") })
                SuccessCheck(shown = checkedIn)
            }
            Text(
                "Press and hold - the fill grows and only a full hold fires.",
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant,
            )
        
}

@Composable
private fun SelectionBarPhotoGridBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
            SelectionActionBar(
                count = 3,
                actions = listOf(R.drawable.ic_download to "Export", R.drawable.ic_delete to "Delete"),
                onClose = { onToast("Cleared") },
                onAction = { onToast("Action") },
            )
            Spacer(Modifier.height(Space.Small))
            PhotoGrid(count = 7, onOpen = { onToast("Photo ${it + 1}") })
        
}

@Composable
private fun CallControlsBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    var muted by g::muted
    var cameraOn by g::cameraOn
            CallControls(
                muted = muted,
                cameraOn = cameraOn,
                onToggleMute = { muted = !muted },
                onToggleCamera = { cameraOn = !cameraOn },
                onEnd = { onToast("Call ended") },
            )
        
}

@Composable
private fun StickyHeadersCollapsingPanelBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    var range by g::range
            Box(Modifier.height(220.dp)) {
                StickyHeaderList(
                    groups = listOf(
                        "Today" to listOf("Session A", "Session B"),
                        "Yesterday" to listOf("Session C", "Session D"),
                        "Last week" to listOf("Session E"),
                    ),
                    onItemClick = { onToast(it) },
                )
            }
            Spacer(Modifier.height(Space.Small))
            Box(Modifier.height(200.dp)) {
                CollapsiblePanel(title = "Filters") {
                    Text("Voltage range", style = MaterialTheme.typography.bodySmall)
                    Text("Only FNB meters", style = MaterialTheme.typography.bodySmall)
                }
            }
        
}

@Composable
private fun VoteShareBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    var myVote by g::myVote
            VoteRow(up = 128, down = 3, myVote = myVote, onVote = { myVote = it })
            Spacer(Modifier.height(Space.Small))
            ShareRow(
                targets = listOf(
                    R.drawable.ic_code to "Copy",
                    R.drawable.ic_download to "Save",
                    R.drawable.ic_arrow_forward to "More",
                ),
                onShare = { onToast("Shared") },
            )
        
}

@Composable
private fun CopyableTypingLoadingBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    var savingDemo by g::savingDemo
            CopyableValue(label = "Hub address", value = "http://192.168.86.100:8791", onCopy = { onToast("Copied") })
            Spacer(Modifier.height(Space.Small))
            TypingIndicator()
            Spacer(Modifier.height(Space.Small))
            LoadingButton(
                label = "Save session",
                loading = savingDemo,
                onClick = {
                    savingDemo = true
                    onToast("Saving…")
                },
            )
        
}

@Composable
private fun ProgressDialogUpdateBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    var showProgress by g::showProgress
            MorphButton(onClick = { showProgress = true }) { Text("Show progress") }
            Spacer(Modifier.height(Space.Small))
            UpdateCard(
                version = "v2.2.0",
                notes = "New components and a faster gallery.",
                onInstall = { onToast("Installing") },
                onDismiss = { onToast("Later") },
            )
        
}

@Composable
private fun SearchHighlightBlooSectionBackend(g: GalleryState) {
    var text by g::text
            SearchHighlightText(
                text = "The charger held 20 V for ten minutes.",
                query = "charger",
            )
            SearchHighlightText(
                text = "The charger held 20 V for ten minutes.",
                query = "held 20",
            )
        
}

@Composable
private fun TransfersBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
            DownloadRow(name = "fnb-session-42.csv", sizeText = "2.1 MB", progress = 0.62f, onCancel = { onToast("Canceled") })
            Spacer(Modifier.height(Space.Small))
            SyncStatusRow(state = SyncState.DONE, detail = "Last sync 2 min ago")
            SyncStatusRow(state = SyncState.SYNCING, detail = "Uploading 3 items")
            SyncStatusRow(state = SyncState.ERROR, detail = "No connection", onRetry = { onToast("Retry") })
        
}

@Composable
private fun StoriesPillTabsBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    var pillTab by g::pillTab
            StoryRow(
                names = listOf("Adi Perets", "Maya Cohen", "Tom Levi", "Ron Katz"),
                unseen = setOf("Maya Cohen", "Ron Katz"),
                onOpen = { onToast(it) },
            )
            Spacer(Modifier.height(Space.Small))
            PillTabs(labels = listOf("All", "Meters", "Logs", "Favorites"), selected = pillTab, onSelect = { pillTab = it })
        
}

@Composable
private fun CollapsingHeroCountdownBlooSectionBackend(g: GalleryState) {
    var heroCollapse by g::heroCollapse
    var page by g::page
            CollapsingHeroHeader(title = "Session 42", subtitle = "Collapses as the page scrolls", collapse = heroCollapse)
            Slider(value = heroCollapse, onValueChange = { heroCollapse = it })
            Spacer(Modifier.height(Space.Cozy))
            CountdownChip(startSec = 90)
        
}

@Composable
private fun CameraViewfinderBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
            CameraViewfinder(onCapture = { onToast("Captured") })
        
}

@Composable
private fun MediaAudioVideoBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    var playing by g::playing
            AudioMessageBubble(durationSec = 14, playing = false, onPlay = { onToast("Playing") })
            Spacer(Modifier.height(Space.Small))
            VideoCard(title = "Charging curve explained", durationSec = 96, onPlay = { onToast("Play video") })
        
}

@Composable
private fun PaginationBlooSectionBackend(g: GalleryState) {
    val colors = MaterialTheme.colorScheme
    var page by g::page
            Pagination(current = page, total = 12, onSelect = { page = it })
            Text("Page $page of 12", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        
}

@Composable
private fun ToggleGroupBlooSectionBackend(g: GalleryState) {
    var checked by g::checked
    var toggleItems by g::toggleItems
            ToggleRowGroup(
                title = "Preferences",
                items = toggleItems,
                onToggle = { index, checked ->
                    toggleItems = toggleItems.toMutableList().also { it[index] = it[index].first to checked }
                },
            )
        
}

@Composable
private fun ThumbnailsTagCloudAvatarBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    var thumbSel by g::thumbSel
            MediaThumbnailStrip(count = 6, selected = thumbSel, onSelect = { thumbSel = it })
            Spacer(Modifier.height(Space.Small))
            TagCloud(
                tags = listOf("usb-c", "bluetooth", "logging", "export", "csv", "alerts", "themes", "foldable", "tablet"),
                onTagClick = { onToast(it) },
            )
            Spacer(Modifier.height(Space.Small))
            AvatarUpload(name = "Adi Perets", onPick = { onToast("Pick a photo") })
        
}

@Composable
private fun SearchHistoryBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    var history by g::history
            SearchHistory(
                history = history,
                onPick = { onToast("Search: $it") },
                onClear = { history = emptyList() },
            )
        
}

@Composable
private fun SuccessScreenBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
            SuccessScreen(
                title = "Session saved",
                message = "1,204 samples exported as CSV.",
                actionLabel = "Done",
                onAction = { onToast("Done") },
            )
        
}

@Composable
private fun WalletCardBlooSectionBackend(g: GalleryState) {
    var expiry by g::expiry
            WalletCard(holder = "ADI PERETS", last4 = "4242", expiry = "09/28")
        
}

@Composable
private fun ConnectionCardBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
            ConnectionCard(
                name = "FNB58",
                transport = "Bluetooth LE · 20 Hz",
                rssi = -62,
                battery = 0.72f,
                charging = false,
                onDisconnect = { onToast("Disconnected") },
            )
        
}

@Composable
private fun WeatherAlbumBlooSectionBackend(g: GalleryState, modifier: Modifier, onToast: (String) -> Unit) {
            WeatherCard(location = "Sunnyvale", temperature = 18, condition = "Clear", high = 21, low = 11)
            Spacer(Modifier.height(Space.Compact))
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Medium)) {
                AlbumTile(title = "Charging", artist = "FNB sessions", onPlay = { onToast("Play") }, modifier = Modifier.weight(1f))
                AlbumTile(title = "Field notes", artist = "Adi", onPlay = { onToast("Play") }, modifier = Modifier.weight(1f))
            }
        
}

@Composable
private fun KanbanBoardBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Space.Compact)) {
                KanbanColumn(
                    title = "To do",
                    cards = listOf(
                        BoardCard("Pair the meter", tag = "ble", count = 2),
                        BoardCard("Export CSV"),
                    ),
                    onCardClick = { onToast(it.title) },
                    onAdd = { onToast("Add a card") },
                )
                KanbanColumn(
                    title = "Doing",
                    accent = colors.tertiary,
                    cards = listOf(BoardCard("Calibrate voltage", tag = "test", count = 5)),
                )
                KanbanColumn(title = "Done", accent = colors.secondary, cards = listOf(BoardCard("Write the queue")))
            }
        
}

@Composable
private fun ProfileCoverThemesBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var themeSel by g::themeSel
            ProfileCoverHeader(name = "Adi Perets", subtitle = "Pixel 9 · 4 projects") {
                MorphIconButton(onClick = { onToast("Edit profile") }, description = "Edit profile") {
                    Icon(painterResource(R.drawable.ic_settings), null)
                }
            }
            Spacer(Modifier.height(Space.Compact))
            ThemeSwitcher(
                swatches = listOf(
                    ThemeSwatch("Blue", colors.primary, colors.secondary, colors.tertiary),
                    ThemeSwatch("Warm", colors.tertiary, colors.primary, colors.secondary),
                    ThemeSwatch("Violet", colors.secondary, colors.tertiary, colors.primary),
                ),
                selected = themeSel,
                onSelect = { themeSel = it },
            )
        
}

@Composable
private fun WizardCardBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var wizardStep by g::wizardStep
            WizardCard(
                steps = listOf("Pair", "Calibrate", "Log"),
                current = wizardStep,
                onStepChange = { wizardStep = it },
                onFinish = { onToast("Wizard finished") },
            ) { step ->
                Text(
                    when (step) {
                        0 -> "Wake the meter and pair it."
                        1 -> "Hold the load steady while it calibrates."
                        else -> "Everything is ready - start logging."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Text("Step $wizardStep", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        
}

@Composable
private fun TypographySpecimenBlooSectionBackend(g: GalleryState) {
    var text by g::text
            val typography = MaterialTheme.typography
            listOf(
                "displayLarge" to typography.displayLarge,
                "displaySmall" to typography.displaySmall,
                "headlineLarge" to typography.headlineLarge,
                "headlineMedium" to typography.headlineMedium,
                "headlineSmall" to typography.headlineSmall,
                "titleLarge" to typography.titleLarge,
                "titleMedium" to typography.titleMedium,
                "titleSmall" to typography.titleSmall,
                "bodyLarge" to typography.bodyLarge,
                "bodyMedium" to typography.bodyMedium,
                "bodySmall" to typography.bodySmall,
                "labelLarge" to typography.labelLarge,
                "labelMedium" to typography.labelMedium,
                "labelSmall" to typography.labelSmall,
            ).forEach { (name, style) ->
                Text(name, style = style, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
        
}

@Composable
private fun IconGridBlooSectionBackend(g: GalleryState, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    var text by g::text
            // every drawable in the app, enumerated from R at runtime
            val icons = remember {
                // only our own icons: transitive R also lists library drawables,
                // and some of those are XML shapes painterResource rejects
                R.drawable::class.java.fields.filter { it.name.startsWith("ic_") }.mapNotNull { field ->
                    runCatching { field.getInt(null) }.getOrNull()?.let { field.name to it }
                }.sortedBy { it.first }
            }
            Text("${icons.size} icons", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.Compact), verticalArrangement = Arrangement.spacedBy(Space.Compact)) {
                icons.forEach { (name, res) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(Space.Vast)) {
                        Icon(painterResource(res), null, Modifier.size(22.dp), tint = colors.onSurface)
                        Text(
                            name.removePrefix("ic_"),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        
}

@Composable
private fun MarqueeDividerBlooSectionBackend(g: GalleryState) {
    var recording by g::recording
            MarqueeText("fnb-session-2026-12-23T12-48-00-0700-bluetooth-le-recording-with-all-groups.csv")
            Spacer(Modifier.height(Space.Compact))
            DividerWithLabel("or continue with")
        
}

@Composable
private fun CallGridBlooSectionBackend(g: GalleryState) {
    var muted by g::muted
            VideoCallGrid(
                participants = listOf("Adi Perets", "Maya Cohen", "Tom Levi", "Ron Katz", "Dana Bar"),
                muted = setOf("Maya Cohen", "Dana Bar"),
            )
        
}

@Composable
private fun SplitPaneBlooSectionBackend(g: GalleryState, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
            SplitPane(
                left = {
                    Surface(shape = MaterialTheme.shapes.medium, color = colors.primaryContainer, modifier = Modifier.fillMaxSize()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Inspector", style = MaterialTheme.typography.labelMedium) }
                    }
                },
                right = {
                    Surface(shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerHigh, modifier = Modifier.fillMaxSize()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Content", style = MaterialTheme.typography.labelMedium) }
                    }
                },
            )
        
}

@Composable
private fun TrendRecorderBlooSectionBackend(g: GalleryState) {
    var recording by g::recording
            TrendCard(label = "Session power", value = "40.1", unit = "W", series = listOf(18f, 26f, 22f, 34f, 30f, 41f))
            Spacer(Modifier.height(Space.Small))
            RecorderCard(
                recording = recording,
                onToggle = { recording = !recording },
                elapsed = "0:%02d".format(if (recording) 7 else 0),
            )
        
}

@Composable
private fun PlayerBlooSectionBackend(g: GalleryState) {
    var playing by g::playing
    var playing2 by g::playing2
    var playerPos by g::playerPos
            FullPlayerControls(
                title = "Charging curve",
                artist = "FNB sessions",
                positionSec = playerPos,
                durationSec = 120,
                playing = playing2,
                onPlayPause = { playing2 = !playing2 },
                onSeek = { playerPos = it },
            )
        
}

@Composable
private fun OtpInboxBlooSectionBackend(g: GalleryState, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    var otpCode by g::otpCode
            OtpCodeDisplay(code = otpCode)
            Spacer(Modifier.height(Space.Small))
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                OutlinedTextField(value = otpCode, onValueChange = { otpCode = it.filter { c -> c.isDigit() }.take(6) }, label = { Text("Code") }, singleLine = true, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(Space.Small))
            Surface(shape = MaterialTheme.shapes.large, color = colors.surfaceContainerLow) {
                Column(Modifier.padding(horizontal = Space.Medium)) {
                    InboxItem(title = "Charge complete", body = "Pixel reached 100% at 25W.", time = "2m", unread = true)
                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f))
                    InboxItem(title = "Export ready", body = "Session CSV is ready to share.", time = "1h", unread = false)
                }
            }
        
}

@Composable
private fun FaqMetricsBlooSectionBackend(g: GalleryState) {
    var recording by g::recording
            FaqList(
                items = listOf(
                    "What is FNB Studio?" to "A USB meter dashboard for FNIRSI FNB58 with recording and live charts.",
                    "Does it work offline?" to "Yes. Device data stays local; no account required.",
                    "How do I export?" to "Use the Record screen to capture a session, then share the CSV.",
                ),
            )
            Spacer(Modifier.height(Space.Compact))
            MetricGrid(
                metrics = listOf("Voltage" to "9.12 V", "Current" to "1.24 A", "Power" to "11.3 W", "Energy" to "2.4 Wh"),
            )
        
}

@Composable
private fun CreditCardBlooSectionBackend(g: GalleryState) {
    var expiry by g::expiry
            CreditCardDisplay(number = "4111111111111111", name = "ADI PERETS", expiry = "12/28")
        
}

@Composable
private fun PaginationPageNumbersBlooSectionBackend(g: GalleryState) {
    val colors = MaterialTheme.colorScheme
    var page by g::page
            Pagination(current = page, total = 10, onSelect = { page = it })
            Spacer(Modifier.height(Space.Small))
            Text("Page $page of 10", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        
}

@Composable
private fun PaymentFieldsBlooSectionBackend(g: GalleryState) {
    var expiry by g::expiry
    var iban by g::iban
            PaymentFields(expiry = expiry, onExpiryChange = { expiry = it }, iban = iban, onIbanChange = { iban = it })
        
}

@Composable
private fun CouponBlooSectionBackend(g: GalleryState) {
    var coupon by g::coupon
            CouponField(value = coupon, onValueChange = { coupon = it }, onApply = {})
        
}

@Composable
private fun NumericStepperBlooSectionBackend(g: GalleryState) {
    var qty by g::qty
            NumericStepper(value = qty, onValueChange = { qty = it }, minValue = 1, maxValue = 10, label = "Quantity")
        
}

@Composable
private fun FilterChipsBlooSectionBackend(g: GalleryState) {
    var filters by g::filters
            FilterChipGroup(options = listOf("USB-C", "PD", "QC", "PPS"), selected = filters, onSelectedChange = { filters = it })
        
}

@Composable
private fun MilestonesBlooSectionBackend(g: GalleryState) {
    var milestones by g::milestones
            MilestoneCard(title = "Release plan", items = milestones, onToggle = { i, v -> milestones = milestones.toMutableList().also { it[i] = it[i].copy(second = v) } })
        
}

@Composable
private fun EmptyStateBlooSectionBackend(g: GalleryState) {
    var filters by g::filters
            EmptyStateCard(title = "No results", body = "Try a different search or clear filters.", action = "Clear filters")
        
}

@Composable
private fun RedactionReadingBlooSectionBackend(g: GalleryState) {
    var text by g::text
    var recording by g::recording
            RedactionCard(email = "adi.perets@example.com")
            Spacer(Modifier.height(Space.Small))
            ReadingStatsCard(text = "FNB Studio is a USB meter dashboard for FNIRSI FNB58 with recording, live charts, and a growing Material 3 component gallery.")
        
}

@Composable
private fun OpsSummaryBlooSectionBackend(g: GalleryState) {
    var qty by g::qty
            OpsCard(wipCount = 5, wipLimit = 5, score = 87, totalCents = 1599, qty = 3f)
        
}

@Composable
private fun EllipsisRankBlooSectionBackend(g: GalleryState) {
    var text by g::text
            EllipsisCard(text = "very-long-filename-with-important-suffix-2026-12-23.apk")
            Spacer(Modifier.height(Space.Small))
            RankStreakCard(rank = 3, total = 120, streakDays = 7)
        
}

@Composable
private fun SubscriptionTagsBlooSectionBackend(g: GalleryState) {
    var text by g::text
            SubscriptionTagsCard(monthlyCents = 1299, yearlyCents = 9999, text = "Build more components for the gallery")
        
}

@Composable
private fun TextStatsBlooSectionBackend(g: GalleryState) {
    var text by g::text
            TextStatsCard(text = "FNB Studio is getting bigger.\nThis is the ultimate gallery.")
        
}

@Composable
private fun TruncateDoseBlooSectionBackend(g: GalleryState) {
    var text by g::text
            TruncateDoseCard(text = "Take with food and water after breakfast for best results.", startHour = 8, timesPerDay = 3)
        
}

@Composable
private fun FabsTapTheFabToCyclePairRecordStopSection2Backend(g: GalleryState) {
 FabsTapTheFabToCyclePairRecordStopSection(g) 
}

@Composable
private fun SwitchesSliderSection2Backend(g: GalleryState, modifier: Modifier) {
 SwitchesSliderSection(g, modifier) 
}

@Composable
private fun TextFieldSection2Backend(g: GalleryState, modifier: Modifier) {
 TextFieldSection(g, modifier) 
}

@Composable
private fun SegmentedPressgrowthgroupSection2Backend(g: GalleryState) {
 SegmentedPressgrowthgroupSection(g) 
}

@Composable
private fun SplitButtonMenuSection2Backend(g: GalleryState) {
 SplitButtonMenuSection(g) 
}

@Composable
private fun TabsStockInPageSubNavigationSection2Backend(g: GalleryState) {
 TabsStockInPageSubNavigationSection(g) 
}

@Composable
private fun RangeSliderStockSection2Backend(g: GalleryState, modifier: Modifier) {
 RangeSliderStockSection(g, modifier) 
}

@Composable
private fun DialogSheetSection2Backend(g: GalleryState) {
 DialogSheetSection(g) 
}

@Composable
private fun SelectionStockCheckboxRadioSection2Backend(g: GalleryState) {
 SelectionStockCheckboxRadioSection(g) 
}

@Composable
private fun PickersStockDateTimeSectionBackend(g: GalleryState, dateState: DatePickerState, timeState: TimePickerState) {
    val colors = MaterialTheme.colorScheme
    var showTime by g::showTime
    var showDate by g::showDate
    var text by g::text
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small)) {
                MorphButton(onClick = { showDate = true }) { Text("Date") }
                MorphButton(
                    onClick = { showTime = true },
                    containerColor = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ) { Text("Time") }
            }
            val dateText = dateState.selectedDateMillis?.let { ms ->
                java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply {
                    timeZone = java.util.TimeZone.getTimeZone("UTC")
                }.format(java.util.Date(ms))
            } ?: "none picked"
            Text("Date: $dateText", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Text("Time: %02d:%02d".format(timeState.hour, timeState.minute), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        
}

@Composable
private fun ToastAppToaststateSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 ToastAppToaststateSection(g, onToast) 
}

@Composable
private fun FabMenuCustomPatternSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 FabMenuCustomPatternSection(g, onToast) 
}

@Composable
private fun StandaloneMenuSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 StandaloneMenuSection(g, onToast) 
}

@Composable
private fun NavigationDrawerStockSection2Backend(g: GalleryState) {
 NavigationDrawerStockSection(g) 
}

@Composable
private fun ListItemsAnimatedDeleteSection2Backend(g: GalleryState, modifier: Modifier) {
 ListItemsAnimatedDeleteSection(g, modifier) 
}

@Composable
private fun RollingNumberRevealTextSection2Backend(g: GalleryState) {
 RollingNumberRevealTextSection(g) 
}

@Composable
private fun GlassCardShellSection2Backend(g: GalleryState, modifier: Modifier) {
 GlassCardShellSection(g, modifier) 
}

@Composable
private fun AppBarsStockSection2Backend(g: GalleryState) {
 AppBarsStockSection(g) 
}

@Composable
private fun SearchBarStockSection2Backend(g: GalleryState, modifier: Modifier) {
 SearchBarStockSection(g, modifier) 
}

@Composable
private fun ToggleButtonGroupExpressiveSection2Backend(g: GalleryState) {
 ToggleButtonGroupExpressiveSection(g) 
}

@Composable
private fun ExposedDropdownStockSection2Backend(g: GalleryState, modifier: Modifier) {
 ExposedDropdownStockSection(g, modifier) 
}

@Composable
private fun DialogVariantsStockSection2Backend(g: GalleryState) {
 DialogVariantsStockSection(g) 
}

@Composable
private fun RichTooltipStockSection2Backend(g: GalleryState) {
 RichTooltipStockSection(g) 
}

@Composable
private fun SegmentedButtonsStockSection2Backend(g: GalleryState) {
 SegmentedButtonsStockSection(g) 
}

@Composable
private fun ChipsStockMoreSection2Backend(g: GalleryState, modifier: Modifier) {
 ChipsStockMoreSection(g, modifier) 
}

@Composable
private fun ProgressStockSection2Backend(g: GalleryState, modifier: Modifier) {
 ProgressStockSection(g, modifier) 
}

@Composable
private fun NavigationRailStockSection2Backend(g: GalleryState, modifier: Modifier) {
 NavigationRailStockSection(g, modifier) 
}

@Composable
private fun CardsStockSection2Backend(g: GalleryState, modifier: Modifier) {
 CardsStockSection(g, modifier) 
}

@Composable
private fun WideNavigationRailStockSectionBackend(g: GalleryState, modifier: Modifier, wideRailState: WideNavigationRailState) {
    var wideRailIndex by g::wideRailIndex
            WideNavigationRail(
                state = wideRailState,
                modifier = Modifier.height(300.dp),
                header = {
                    Text(
                        "Menu",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(Space.Roomy),
                    )
                },
            ) {
                val railExpanded = wideRailState.targetValue == WideNavigationRailValue.Expanded
                listOf("Meter" to R.drawable.ic_bolt, "Logs" to R.drawable.ic_flag, "More" to R.drawable.ic_more_vert)
                    .forEachIndexed { i, (label, icon) ->
                        WideNavigationRailItem(
                            selected = wideRailIndex == i,
                            onClick = { wideRailIndex = i },
                            icon = { Icon(painterResource(icon), null) },
                            label = { Text(label) },
                            railExpanded = railExpanded,
                        )
                    }
            }
        
}

@Composable
private fun BasicAlertDialogStockSection2Backend(g: GalleryState) {
 BasicAlertDialogStockSection(g) 
}

@Composable
private fun LegibleTextOnGlassBlooSection2Backend(g: GalleryState, modifier: Modifier) {
 LegibleTextOnGlassBlooSection(g, modifier) 
}

@Composable
private fun KeyboardShortcutsBlooSection2Backend(g: GalleryState) {
 KeyboardShortcutsBlooSection(g) 
}

@Composable
private fun MotionEntranceBlooSection2Backend(g: GalleryState, modifier: Modifier) {
 MotionEntranceBlooSection(g, modifier) 
}

@Composable
private fun TiltBlooSection2Backend(g: GalleryState, modifier: Modifier) {
 TiltBlooSection(g, modifier) 
}

@Composable
private fun ToastsPileBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 ToastsPileBlooSection(g, onToast) 
}

@Composable
private fun DeviceSheetBlooSection2Backend(g: GalleryState) {
 DeviceSheetBlooSection(g) 
}

@Composable
private fun LiquidGlassSurfaceBlooSection2Backend(g: GalleryState, modifier: Modifier) {
 LiquidGlassSurfaceBlooSection(g, modifier) 
}

@Composable
private fun IconButtonMatrixStockSection2Backend(g: GalleryState) {
 IconButtonMatrixStockSection(g) 
}

@Composable
private fun ToggleButtonsStockSection2Backend(g: GalleryState) {
 ToggleButtonsStockSection(g) 
}

@Composable
private fun TabsStockVariantsSection2Backend(g: GalleryState) {
 TabsStockVariantsSection(g) 
}

@Composable
private fun TextFieldsStockSection2Backend(g: GalleryState, modifier: Modifier) {
 TextFieldsStockSection(g, modifier) 
}

@Composable
private fun MenuItemVariantsStockSection2Backend(g: GalleryState) {
 MenuItemVariantsStockSection(g) 
}

@Composable
private fun ScrollableTabRowsStockSection2Backend(g: GalleryState) {
 ScrollableTabRowsStockSection(g) 
}

@Composable
private fun FabMenuToggleStockExpressiveSection2Backend(g: GalleryState) {
 FabMenuToggleStockExpressiveSection(g) 
}

@Composable
private fun ScrimStockSection2Backend(g: GalleryState, modifier: Modifier) {
 ScrimStockSection(g, modifier) 
}

@Composable
private fun AppBarRowColumnExpressiveSection2Backend(g: GalleryState) {
 AppBarRowColumnExpressiveSection(g) 
}

@Composable
private fun EmptyErrorStatesBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 EmptyErrorStatesBlooSection(g, onToast) 
}

@Composable
private fun SettingsGroupBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 SettingsGroupBlooSection(g, onToast) 
}

@Composable
private fun ChatBubblesBlooSection2Backend(g: GalleryState) {
 ChatBubblesBlooSection(g) 
}

@Composable
private fun NoticesBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 NoticesBlooSection(g, onToast) 
}

@Composable
private fun StatCardsBlooSection2Backend(g: GalleryState, modifier: Modifier) {
 StatCardsBlooSection(g, modifier) 
}

@Composable
private fun QuantityStepperBlooSection2Backend(g: GalleryState) {
 QuantityStepperBlooSection(g) 
}

@Composable
private fun PinInputBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 PinInputBlooSection(g, onToast) 
}

@Composable
private fun MediaPlayerBlooSection2Backend(g: GalleryState) {
 MediaPlayerBlooSection(g) 
}

@Composable
private fun OnboardingPagerBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 OnboardingPagerBlooSection(g, onToast) 
}

@Composable
private fun CodeBlockBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 CodeBlockBlooSection(g, onToast) 
}

@Composable
private fun AvatarHeaderBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 AvatarHeaderBlooSection(g, onToast) 
}

@Composable
private fun AvatarStackFileRowBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 AvatarStackFileRowBlooSection(g, onToast) 
}

@Composable
private fun DetailRowsBreadcrumbsBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 DetailRowsBreadcrumbsBlooSection(g, onToast) 
}

@Composable
private fun ChecklistBlooSection2Backend(g: GalleryState) {
 ChecklistBlooSection(g) 
}

@Composable
private fun PasswordChatInputBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 PasswordChatInputBlooSection(g, onToast) 
}

@Composable
private fun FeedRowsBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 FeedRowsBlooSection(g, onToast) 
}

@Composable
private fun PollBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 PollBlooSection(g, onToast) 
}

@Composable
private fun CommandPaletteBlooSection2Backend(g: GalleryState) {
 CommandPaletteBlooSection(g) 
}

@Composable
private fun PlansOrderBlooSection2Backend(g: GalleryState, modifier: Modifier, onToast: (String) -> Unit) {
 PlansOrderBlooSection(g, modifier, onToast) 
}

@Composable
private fun SignInPermissionBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 SignInPermissionBlooSection(g, onToast) 
}

@Composable
private fun TimerCarouselBlooSection2Backend(g: GalleryState, modifier: Modifier) {
 TimerCarouselBlooSection(g, modifier) 
}

@Composable
private fun HoldToConfirmSuccessBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 HoldToConfirmSuccessBlooSection(g, onToast) 
}

@Composable
private fun SelectionBarPhotoGridBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 SelectionBarPhotoGridBlooSection(g, onToast) 
}

@Composable
private fun CallControlsBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 CallControlsBlooSection(g, onToast) 
}

@Composable
private fun StickyHeadersCollapsingPanelBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 StickyHeadersCollapsingPanelBlooSection(g, onToast) 
}

@Composable
private fun VoteShareBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 VoteShareBlooSection(g, onToast) 
}

@Composable
private fun CopyableTypingLoadingBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 CopyableTypingLoadingBlooSection(g, onToast) 
}

@Composable
private fun ProgressDialogUpdateBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 ProgressDialogUpdateBlooSection(g, onToast) 
}

@Composable
private fun SearchHighlightBlooSection2Backend(g: GalleryState) {
 SearchHighlightBlooSection(g) 
}

@Composable
private fun TransfersBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 TransfersBlooSection(g, onToast) 
}

@Composable
private fun StoriesPillTabsBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 StoriesPillTabsBlooSection(g, onToast) 
}

@Composable
private fun CollapsingHeroCountdownBlooSection2Backend(g: GalleryState) {
 CollapsingHeroCountdownBlooSection(g) 
}

@Composable
private fun CameraViewfinderBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 CameraViewfinderBlooSection(g, onToast) 
}

@Composable
private fun MediaAudioVideoBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 MediaAudioVideoBlooSection(g, onToast) 
}

@Composable
private fun PaginationBlooSection2Backend(g: GalleryState) {
 PaginationBlooSection(g) 
}

@Composable
private fun ToggleGroupBlooSection2Backend(g: GalleryState) {
 ToggleGroupBlooSection(g) 
}

@Composable
private fun ThumbnailsTagCloudAvatarBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 ThumbnailsTagCloudAvatarBlooSection(g, onToast) 
}

@Composable
private fun SearchHistoryBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 SearchHistoryBlooSection(g, onToast) 
}

@Composable
private fun SuccessScreenBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 SuccessScreenBlooSection(g, onToast) 
}

@Composable
private fun WalletCardBlooSection2Backend(g: GalleryState) {
 WalletCardBlooSection(g) 
}

@Composable
private fun ConnectionCardBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 ConnectionCardBlooSection(g, onToast) 
}

@Composable
private fun WeatherAlbumBlooSection2Backend(g: GalleryState, modifier: Modifier, onToast: (String) -> Unit) {
 WeatherAlbumBlooSection(g, modifier, onToast) 
}

@Composable
private fun KanbanBoardBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 KanbanBoardBlooSection(g, onToast) 
}

@Composable
private fun ProfileCoverThemesBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 ProfileCoverThemesBlooSection(g, onToast) 
}

@Composable
private fun WizardCardBlooSection2Backend(g: GalleryState, onToast: (String) -> Unit) {
 WizardCardBlooSection(g, onToast) 
}

@Composable
private fun TypographySpecimenBlooSection2Backend(g: GalleryState) {
 TypographySpecimenBlooSection(g) 
}

@Composable
private fun IconGridBlooSection2Backend(g: GalleryState, modifier: Modifier) {
 IconGridBlooSection(g, modifier) 
}

@Composable
private fun MarqueeDividerBlooSection2Backend(g: GalleryState) {
 MarqueeDividerBlooSection(g) 
}

@Composable
private fun CallGridBlooSection2Backend(g: GalleryState) {
 CallGridBlooSection(g) 
}

@Composable
private fun SplitPaneBlooSection2Backend(g: GalleryState, modifier: Modifier) {
 SplitPaneBlooSection(g, modifier) 
}

@Composable
private fun TrendRecorderBlooSection2Backend(g: GalleryState) {
 TrendRecorderBlooSection(g) 
}

@Composable
private fun PlayerBlooSection2Backend(g: GalleryState) {
 PlayerBlooSection(g) 
}

@Composable
private fun OtpInboxBlooSection2Backend(g: GalleryState, modifier: Modifier) {
 OtpInboxBlooSection(g, modifier) 
}

@Composable
private fun FaqMetricsBlooSection2Backend(g: GalleryState) {
 FaqMetricsBlooSection(g) 
}

@Composable
private fun CreditCardBlooSection2Backend(g: GalleryState) {
 CreditCardBlooSection(g) 
}

@Composable
private fun PaginationPageNumbersBlooSection2Backend(g: GalleryState) {
 PaginationPageNumbersBlooSection(g) 
}

@Composable
private fun PaymentFieldsBlooSection2Backend(g: GalleryState) {
 PaymentFieldsBlooSection(g) 
}

@Composable
private fun CouponBlooSection2Backend(g: GalleryState) {
 CouponBlooSection(g) 
}

@Composable
private fun NumericStepperBlooSection2Backend(g: GalleryState) {
 NumericStepperBlooSection(g) 
}

@Composable
private fun FilterChipsBlooSection2Backend(g: GalleryState) {
 FilterChipsBlooSection(g) 
}

@Composable
private fun MilestonesBlooSection2Backend(g: GalleryState) {
 MilestonesBlooSection(g) 
}

@Composable
private fun EmptyStateBlooSection2Backend(g: GalleryState) {
 EmptyStateBlooSection(g) 
}

@Composable
private fun RedactionReadingBlooSection2Backend(g: GalleryState) {
 RedactionReadingBlooSection(g) 
}

@Composable
private fun OpsSummaryBlooSection2Backend(g: GalleryState) {
 OpsSummaryBlooSection(g) 
}

@Composable
private fun EllipsisRankBlooSection2Backend(g: GalleryState) {
 EllipsisRankBlooSection(g) 
}

@Composable
private fun SubscriptionTagsBlooSection2Backend(g: GalleryState) {
 SubscriptionTagsBlooSection(g) 
}

@Composable
private fun TextStatsBlooSection2Backend(g: GalleryState) {
 TextStatsBlooSection(g) 
}

@Composable
private fun TruncateDoseBlooSection2Backend(g: GalleryState) {
 TruncateDoseBlooSection(g) 
}

@Composable
private fun AdaptiveLayoutBlooSectionBackend(g: GalleryState, modifier: Modifier, adaptive: AdaptiveState) {
    val colors = MaterialTheme.colorScheme
            Text(
                "${adaptive.mode.label} · ${adaptive.widthDp.toInt()} × ${adaptive.heightDp.toInt()} dp",
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                "Content max ${adaptive.contentMaxWidth.value.toInt()} dp · rail expanded ${adaptive.railExpanded} · two-pane logs ${adaptive.useTwoPaneLogs}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            adaptive.hinge.label?.let {
                Text("Hinge: $it", style = MaterialTheme.typography.bodySmall, color = colors.primary)
            }
            val columns = when (adaptive.mode) {
                LayoutMode.COMPACT -> 1
                LayoutMode.MEDIUM -> 2
                LayoutMode.EXPANDED -> 3
            }
            Text(
                "This block reflows: $columns column(s)",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Space.Small), modifier = Modifier.fillMaxWidth()) {
                repeat(columns) { i ->
                    Surface(
                        shape = TileShape,
                        color = colors.secondaryContainer,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            "Pane ${i + 1}",
                            Modifier.padding(Space.Medium),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSecondaryContainer,
                        )
                    }
                }
            }
        
}

@Composable
private fun MetricTilesBlooSectionBackend(g: GalleryState, modifier: Modifier, adaptive: AdaptiveState) {
    val colors = MaterialTheme.colorScheme
            val tempColor = rememberTempColor(36.5)
            val metrics: List<@Composable (Modifier) -> Unit> = listOf(
                { m ->
                    MetricTile(
                        icon = R.drawable.ic_bolt, label = "Voltage", value = "20.02", unit = "V",
                        footnote = "avg 19.87 · max 20.31", container = colors.surfaceContainerHigh, modifier = m,
                    )
                },
                { m ->
                    MetricTile(
                        icon = R.drawable.ic_flash_on, label = "Power", value = "40.1", unit = "W",
                        footnote = "peak 41.8 W", container = colors.surfaceContainerHigh, modifier = m,
                    )
                },
                { m ->
                    MetricTile(
                        icon = R.drawable.ic_thermostat, label = "Temperature", value = "36.5", unit = "°C",
                        footnote = "warm", container = colors.surfaceContainerHigh, modifier = m,
                        valueColor = tempColor,
                    )
                },
                { m ->
                    MetricTile(
                        icon = R.drawable.ic_battery_full, label = "Capacity", value = "1.24", unit = "Ah",
                        footnote = "over limit", container = colors.errorContainer, modifier = m, alert = true,
                    )
                },
            )
            val metricColumns = if (adaptive.mode == LayoutMode.COMPACT) 1 else 2
            metrics.chunked(metricColumns).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(Space.Small), modifier = Modifier.fillMaxWidth()) {
                    rowItems.forEach { tile -> Box(Modifier.weight(1f)) { tile(Modifier.fillMaxWidth()) } }
                    repeat(metricColumns - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        
}

@Composable
private fun FloatingBarBlooSectionBackend(g: GalleryState, modifier: Modifier, adaptive: AdaptiveState) {
    val colors = MaterialTheme.colorScheme
    var barTab by g::barTab
    var showShortcuts by g::showShortcuts
            val destinations = if (adaptive.mode == LayoutMode.COMPACT) {
                listOf(
                    "Meter" to R.drawable.ic_bolt,
                    "Logs" to R.drawable.ic_flag,
                    "Settings" to R.drawable.ic_more_vert,
                )
            } else {
                listOf(
                    "Meter" to R.drawable.ic_bolt,
                    "Lab" to R.drawable.ic_flash_on,
                    "Logs" to R.drawable.ic_flag,
                    "Settings" to R.drawable.ic_more_vert,
                )
            }
            Text(
                if (adaptive.mode == LayoutMode.COMPACT) {
                    "Horizontal bar · 3 destinations on compact"
                } else {
                    "Horizontal bar · 4 destinations + vertical bar from medium up"
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            StudioHorizontalFloatingBar(
                tabs = destinations,
                selectedTab = barTab.coerceAtMost(destinations.lastIndex),
                onSelectTab = { barTab = it },
                primary = PrimaryAction(
                    icon = R.drawable.ic_bluetooth_searching,
                    label = "Scan",
                    onClick = {},
                ),
                showPair = adaptive.isWide,
                onPair = {},
            )
            if (adaptive.isWide) {
                Row(Modifier.height(320.dp), horizontalArrangement = Arrangement.spacedBy(Space.Loose)) {
                    StudioVerticalFloatingBar(
                        primary = PrimaryAction(
                            icon = R.drawable.ic_fiber_manual_record,
                            label = "Record",
                            onClick = {},
                        ),
                        showPair = true,
                        onPair = {},
                        onShowShortcuts = { showShortcuts = true },
                    )
                    Text(
                        "Vertical bar for medium/expanded windows",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    )
                }
            }
        
}

@Composable
private fun CascadeBlooSectionBackend(g: GalleryState, modifier: Modifier, cascadeProgress: Animatable<Float, AnimationVector1D>, cascadeScope: CoroutineScope) {
    val colors = MaterialTheme.colorScheme
            val cascade = remember { newCascade { cascadeProgress.value } }
            CompositionLocalProvider(LocalCascade provides cascade) {
                Column(verticalArrangement = Arrangement.spacedBy(Space.Small)) {
                    repeat(4) { i ->
                        Surface(
                            shape = TileShape,
                            color = colors.tertiaryContainer,
                            modifier = Modifier.fillMaxWidth().cascadeItem(),
                        ) {
                            Text(
                                "Cascade ${i + 1}",
                                Modifier.padding(Space.Medium),
                                color = colors.onTertiaryContainer,
                            )
                        }
                    }
                }
            }
            MorphButton(
                onClick = {
                    cascadeScope.launch {
                        cascadeProgress.snapTo(0f)
                        cascadeProgress.animateTo(1f, tween(Timing.GLIDE))
                    }
                },
            ) { Text("Replay cascade") }
        
}

@Composable
private fun SectionHeaderReactionsBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    var myReaction by g::myReaction
            SectionHeaderWithAction(title = "Charger notes", actionLabel = "See all", onAction = { onToast("See all") })
            Spacer(Modifier.height(Space.Cozy))
            ReactionRow(
                reactions = listOf(Reaction("👍", 12), Reaction("🔥", 4), Reaction("🤯", 1)),
                myReaction = myReaction,
                onToggle = { myReaction = if (myReaction == it) null else it },
            )
        
}

@Composable
private fun CoachMarkNpsBlooSectionBackend(g: GalleryState, onToast: (String) -> Unit) {
    var nps by g::nps
    var filters by g::filters
            CoachMark(
                title = "New: the style FAB",
                message = "The FAB at the bottom right filters the gallery by component style.",
                onDismiss = { onToast("Got it") },
                onSkip = { onToast("Skipped") },
            )
            Spacer(Modifier.height(Space.Compact))
            NpsScale(selected = nps, onSelect = { nps = it })
        
}
