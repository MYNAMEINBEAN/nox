"""NOX server layout — single source of truth for the minimal server design.

Font style: small-caps unicode (ɴᴏx) + ﹒ prefix on text channels, symbol
prefixes on voice. Channel name constants live here — cogs import them, never
hardcode names.
"""
import discord

PINK = 0xFF6EC7

_SC = str.maketrans(
    "abcdefghijklmnopqrstuvwxyz",
    "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢ")


def sc(s: str) -> str:
    """'general' -> 'ɢᴇɴᴇʀᴀʟ' (small caps)."""
    return s.translate(_SC)


def tc(s: str) -> str:
    """text channel: 'general' -> '﹒ɢᴇɴᴇʀᴀʟ'."""
    return f"﹒{sc(s)}"


# canonical channel names
RULES       = tc("rules")
RELEASES    = tc("releases")
DOWNLOADS   = tc("downloads")
GUIDES      = tc("guides")
GENERAL     = tc("general")
CLIPS       = tc("clips")
FINDS       = tc("finds")
CONFIGS     = tc("configs")
SUGGEST     = tc("suggest")
HELP        = tc("help")
STAFF_CHAT  = tc("staff")
TICKET_LOGS = tc("logs")

CLIP_CHANNELS = {CLIPS, FINDS}      # auto-thread + ⭐ targets

# categories (small caps)
CAT_NOX       = sc("nox")
CAT_COMMUNITY = sc("community")
CAT_SUPPORT   = sc("support")
CAT_VOICE     = sc("voice")
CAT_STAFF     = sc("staff")

# voice channels (spaces allowed -> full small caps + symbol)
J2C_LOBBY = f"₊ {sc('create vc')}"
LOUNGE    = f"✦ {sc('lounge')}"
AFK       = f"💤 {sc('afk')}"
VC_PREFIX = "・"                    # spawned j2c channels: '・<name>'

OWNER_PERMS = discord.PermissionOverwrite(
    manage_channels=True, manage_permissions=True,
    mute_members=True, deafen_members=True, move_members=True,
    stream=True, connect=True, speak=True)

# (category, hidden, [ (name, topic, read_only) ])
LAYOUT = [
    (CAT_NOX, False, [
        (RULES,     "rules + getting started — grab the client in ﹒ᴅᴏᴡɴʟᴏᴀᴅꜱ", True),
        (RELEASES,  "new versions + SHA-256 — verify jars before running", True),
        (DOWNLOADS, "latest NOX client jar — premium keys via /buy", True),
        (GUIDES,    "setup, keybinds, per-server presets", True),
    ]),
    (CAT_COMMUNITY, False, [
        (GENERAL, "nox chat — english in public channels", False),
        (CLIPS,   "share clips, base finds & showcases — media or link, auto-threads", False),
        (FINDS,   "coords & bases you found — screenshots welcome", False),
        (CONFIGS, "module presets — NOXCFG share strings", False),
        (SUGGEST, "feature requests + feedback", False),
    ]),
    (CAT_SUPPORT, False, [
        (HELP, "questions + bug reports — /ticket opens a private ticket", False),
    ]),
    (CAT_VOICE, False, []),         # voice channels created separately
    (CAT_STAFF, True, [
        (STAFF_CHAT,  "staff only", False),
        (TICKET_LOGS, "ticket transcripts", False),
    ]),
]

VOICE_CHANNELS = [
    (J2C_LOBBY, dict(user_limit=1)),       # 1 slot: join -> spawned vc -> moved
    (LOUNGE,    {}),                        # static hangout
    (AFK,       {}),                        # set as guild afk_channel
]

# migrate legacy/plain names -> decorated (rename keeps channel history)
RENAME = {
    "welcome": RULES, "rules": RULES, "announcements": RELEASES,
    "releases": RELEASES, "downloads": DOWNLOADS, "guides": GUIDES,
    "general": GENERAL, "chat": GENERAL, "clips": CLIPS, "finds": FINDS,
    "config-share": CONFIGS, "configs": CONFIGS, "suggestions": SUGGEST,
    "help": HELP, "support-chat": HELP,
    "staff-chat": STAFF_CHAT, "staff": STAFF_CHAT,
    "ticket-logs": TICKET_LOGS, "logs": TICKET_LOGS,
    "＋ create vc": J2C_LOBBY, "create vc": J2C_LOBBY,
    "info": CAT_NOX, "community": CAT_COMMUNITY,
    "support": CAT_SUPPORT, "voice": CAT_VOICE, "staff": CAT_STAFF,
}

WELCOME = {
    "title": "NOX",
    "body": (
        "DonutSMP client — basefinding radar, AC-safe automation.\n\n"
        "**start**\n"
        f"﹒{RELEASES} — latest version + sha256\n"
        f"﹒{DOWNLOADS} — client jar\n"
        f"﹒{HELP} — questions, /ticket for private support\n\n"
        "**rules**\n"
        "﹒respect others — no scamming, no ratting\n"
        "﹒no external invites, no account links\n"
        "﹒english in public channels"),
}


def overwrites_for(guild: discord.Guild, *, hidden: bool,
                   read_only: bool) -> dict:
    ow = {}
    if hidden:
        ow[guild.default_role] = discord.PermissionOverwrite(view_channel=False)
        staff = discord.utils.get(guild.roles, name="Staff")
        if staff:
            ow[staff] = discord.PermissionOverwrite(view_channel=True)
    elif read_only:
        ow[guild.default_role] = discord.PermissionOverwrite(
            send_messages=False, add_reactions=True)
    return ow


async def apply(guild: discord.Guild, log=print) -> list[str]:
    """Create-or-update the full layout. Idempotent — existing channels keep
    their history, only name/topic/perms are refreshed."""
    out = []

    # migrate legacy names first so decorated names don't collide
    names = {c.name for c in guild.channels}
    for ch in guild.channels:
        new = RENAME.get(ch.name)
        if new and new not in names:
            await ch.edit(name=new)
            out.append(f"~ {ch.name} -> {new}")
            names.discard(ch.name); names.add(new)

    for cat_name, hidden, channels in LAYOUT:
        cat = discord.utils.get(guild.categories, name=cat_name)
        cat_ow = overwrites_for(guild, hidden=hidden, read_only=False)
        if cat is None:
            cat = await guild.create_category(cat_name, overwrites=cat_ow)
            out.append(f"+ category {cat_name}")
        else:
            await cat.edit(overwrites=cat_ow)

        for name, topic, read_only in channels:
            ow = overwrites_for(guild, hidden=hidden, read_only=read_only)
            ch = discord.utils.get(guild.text_channels, name=name)
            if ch is None:
                await guild.create_text_channel(
                    name, category=cat, topic=topic, overwrites=ow)
                out.append(f"+ #{name}")
            else:
                await ch.edit(category=cat, topic=topic,
                              overwrites=ow, sync_permissions=False)
                out.append(f"= #{name}")

    voice_cat = discord.utils.get(guild.categories, name=CAT_VOICE)
    for vname, kw in VOICE_CHANNELS:
        vc = discord.utils.get(guild.voice_channels, name=vname)
        if vc is None:
            await guild.create_voice_channel(vname, category=voice_cat, **kw)
            out.append(f"+ vc {vname}")
        else:
            await vc.edit(category=voice_cat, **kw)
            out.append(f"= vc {vname}")

    afk = discord.utils.get(guild.voice_channels, name=AFK)
    if afk and guild.afk_channel != afk:
        try:
            await guild.edit(afk_channel=afk, afk_timeout=300)
            out.append("+ afk channel set")
        except discord.Forbidden:
            out.append("! afk channel skipped (no Manage Server)")

    log("\n".join(out) if out else "layout already up to date")
    return out


async def seed_welcome(guild: discord.Guild, icon_path: str,
                       log=print) -> None:
    """Post the branded rules embed in the rules channel once."""
    ch = discord.utils.get(guild.text_channels, name=RULES)
    if ch is None:
        log("! rules channel missing, skipped seed")
        return
    async for m in ch.history(limit=20):
        if m.author.bot and m.embeds and m.embeds[0].title == WELCOME["title"]:
            log("= welcome embed already posted")
            return
    e = discord.Embed(title=WELCOME["title"], description=WELCOME["body"],
                      colour=PINK)
    e.set_footer(text="NOX Client").timestamp = discord.utils.utcnow()
    import os
    kw = {}
    if os.path.exists(icon_path):
        kw["file"] = discord.File(icon_path, filename="icon.png")
        e.set_thumbnail(url="attachment://icon.png")
    msg = await ch.send(embed=e, **kw)
    try:
        await msg.pin()
    except discord.HTTPException:
        pass
    log("+ welcome embed pinned")
