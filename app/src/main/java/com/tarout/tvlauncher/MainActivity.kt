confirmButton = {
                TextButton(onClick = { showAllAppsDialog = false }) {
                    Text("إغلاق", color = Color(0xFF38BDF8))
                }
            }
        )
    }
}
}

@Composable
private fun TvActionChip(title: String, onClick: () -> Unit) {
var focused by remember { mutableStateOf(false) }
Surface(
modifier = Modifier
.onFocusChanged { focused = it.isFocused }
.focusable()
.clickable { onClick() },
color = if (focused) Color(0xFF1D4ED8).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.08f),
shape = RoundedCornerShape(12.dp),
border = BorderStroke(
width = if (focused) 2.dp else 1.dp,
color = if (focused) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.14f)
)
) {
Text(
text = title,
color = Color.White,
fontSize = 14.sp,
fontWeight = FontWeight.Medium,
modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
)
}
}

@Composable
private fun TvAppCard(label: String, onClick: () -> Unit) {
var focused by remember { mutableStateOf(false) }
Box(
modifier = Modifier
.width(175.dp)
.height(74.dp)
.onFocusChanged { focused = it.isFocused }
.focusable()
.clip(RoundedCornerShape(16.dp))
.background(if (focused) Color(0xFF1E293B) else Color.White.copy(alpha = 0.07f))
.border(
width = if (focused) 2.dp else 1.dp,
color = if (focused) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.14f),
shape = RoundedCornerShape(16.dp)
)
.clickable { onClick() }
.padding(horizontal = 14.dp),
contentAlignment = Alignment.Center
) {
Text(
text = label,
color = Color.White,
fontSize = 15.sp,
fontWeight = FontWeight.SemiBold,
maxLines = 1,
overflow = TextOverflow.Ellipsis
)
}
}

private fun checkNetworkConnected(context: Context): Boolean {
val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
val network = cm.activeNetwork ?: return false
val caps = cm.getNetworkCapabilities(network) ?: return false
return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

private fun formatDuration(duration: Duration): String {
val totalSeconds = duration.seconds.coerceAtLeast(0)
val hours = totalSeconds / 3600
val minutes = (totalSeconds % 3600) / 60
return String.format(Locale.getDefault(), "%02d:%02d", hours, minutes)
}

private fun getLaunchableApps(context: Context): List<TvAppInfo> {
val pm = context.packageManager
val leanbackIntent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
val resolved = pm.queryIntentActivities(leanbackIntent, PackageManager.MATCH_ALL)
return resolved
.mapNotNull { info ->
val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
if (label.isNotEmpty() && pkg != context.packageName) TvAppInfo(label, pkg) else null
}
.distinctBy { it.packageName }
.sortedBy { it.label }
}

private fun launchApp(context: Context, packageName: String) {
val pm = context.packageManager
val intent = pm.getLeanbackLaunchIntentForPackage(packageName) ?: pm.getLaunchIntentForPackage(packageName)
if (intent != null) {
intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
context.startActivity(intent)
}
}
