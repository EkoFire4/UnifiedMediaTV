package com.ekofire4.unifiedmediatv.live

private var failures = 0
private fun check(name: String, cond: Boolean) {
    if (!cond) { failures++; println("FAIL: $name") } else println("ok: $name")
}

fun main() {
    // validation
    check("m3u ok", validateSource(SourceInput(SourceKind.M3U, url = "https://x.test/p.m3u")) == SourceCheck.Valid)
    check("m3u no scheme", validateSource(SourceInput(SourceKind.M3U, url = "x.test/p.m3u")) is SourceCheck.Invalid)
    check("m3u spaces", validateSource(SourceInput(SourceKind.M3U, url = "http://x.test/a b")) is SourceCheck.Invalid)
    check("xtream needs user", (validateSource(SourceInput(SourceKind.XTREAM, url = "http://h", password = "p")) as SourceCheck.Invalid).field == "username")
    check("xtream needs pass", (validateSource(SourceInput(SourceKind.XTREAM, url = "http://h", username = "u")) as SourceCheck.Invalid).field == "password")
    check("xtream ok", validateSource(SourceInput(SourceKind.XTREAM, url = "http://h", username = "u", password = "p")) == SourceCheck.Valid)
    check("stalker bad mac", validateSource(SourceInput(SourceKind.STALKER, url = "http://h", mac = "123")) is SourceCheck.Invalid)
    check("stalker ok", validateSource(SourceInput(SourceKind.STALKER, url = "http://h", mac = "00:1A:79:AB:CD:EF")) == SourceCheck.Valid)

    // redaction
    val a = redactSecrets("http://u:pw@host/get.php?username=bob&password=hunter2&type=m3u")
    check("redact userinfo", !a.contains("u:pw") && a.contains("***@"))
    check("redact query", !a.contains("bob") && !a.contains("hunter2") && a.contains("type=m3u"))
    val b = redactSecrets("http://host:8080/live/bob/hunter2/123.ts")
    check("redact path creds", !b.contains("bob") && !b.contains("hunter2") && b.endsWith("123.ts"))
    check("redact mac", !redactSecrets("mac 00:1A:79:AB:CD:EF ok").contains("00:1A"))
    check("redact token", !redactSecrets("x?token=abc123&y=1").contains("abc123"))

    // filtering
    val rows = listOf(
        ChannelRow(1, "BBC One", "UK", 1, true, 300),
        ChannelRow(2, "Sky Sports", "Sport", 2, false, 500, true),
        ChannelRow(3, "Café TV", "", 3, true),
        ChannelRow(4, "ITV", "UK", 4),
    )
    check("all", applyFilter(rows, ChannelFilter.All).size == 4)
    check("fav", applyFilter(rows, ChannelFilter.Favourites).map { it.id } == listOf(1L, 3L))
    check("recents newest first", applyFilter(rows, ChannelFilter.Recents).map { it.id } == listOf(2L, 1L))
    check("catchup", applyFilter(rows, ChannelFilter.Catchup).map { it.id } == listOf(2L))
    check("group", applyFilter(rows, ChannelFilter.Group("UK")).map { it.id } == listOf(1L, 4L))
    check("search accent", applyFilter(rows, ChannelFilter.All, "cafe").map { it.id } == listOf(3L))
    check("search number", applyFilter(rows, ChannelFilter.All, "4").map { it.id } == listOf(4L))
    check("search in filter", applyFilter(rows, ChannelFilter.Favourites, "bbc").map { it.id } == listOf(1L))
    check("groups", groupsOf(rows) == listOf("UK" to 2, "Sport" to 1, "Uncategorised" to 1))

    // zap
    check("zap next", zap(rows, 1, 1)?.id == 2L)
    check("zap wrap fwd", zap(rows, 4, 1)?.id == 1L)
    check("zap wrap back", zap(rows, 1, -1)?.id == 4L)
    check("zap unknown", zap(rows, 99, 1)?.id == 1L)
    check("zap empty", zap(emptyList(), 1, 1) == null)

    // progress
    check("progress mid", programmeProgress(0, 100, 50) == 0.5f)
    check("progress clamp", programmeProgress(0, 100, 500) == 1f)
    check("progress invalid", programmeProgress(100, 100, 5) == null)

    if (failures > 0) { println("$failures failure(s)"); kotlin.system.exitProcess(1) }
    println("all passed")
}
