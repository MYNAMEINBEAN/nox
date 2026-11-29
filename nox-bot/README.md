# NOXBot

Setup:
    python3 -m venv .venv && ./.venv/bin/pip install -r requirements.txt
    cp .env.example .env   # paste your rotated bot token + guild id
    ./.venv/bin/python bot.py

Bot needs: Manage Roles, Manage Channels, Manage Messages, Moderate Members,
Send Messages, Embed Links + Server Members intent enabled in the dev portal.

Slash commands: /role /ticket /timeout /post /issue /buy /setup /invite /discord /vc

## Server layout
`layout.py` is the single source of truth for the minimal channel design —
small-caps unicode names (`﹒ɴᴀᴍᴇ`), 5 categories (ɴᴏx / ᴄᴏᴍᴍᴜɴɪᴛʏ /
ꜱᴜᴘᴘᴏʀᴛ / ᴠᴏɪᴄᴇ / ꜱᴛᴀꜰꜰ), 15 channels. Legacy plain names auto-rename
(`RENAME` map) so history is kept. Apply it:

    ./.venv/bin/python provision.py            # create/update channels, seed welcome
    ./.venv/bin/python provision.py --prune    # list stray channels
    ./.venv/bin/python provision.py --prune --yes  # delete strays
    /setup                                     # re-apply from Discord (admin)

## Join-to-Create voice
Members join `＋ create vc` (in the `voice` category) → a personal
`・<name>` channel spawns, they get full control + `/vc` commands
(rename/limit/lock/unlock/kick). Empty spawned channels self-delete;
owner leaving transfers ownership to the next member.

## Clip sharing
Posts with attachments or links in `#clips` (and `#finds` if added)
get a ⭐ reaction + auto-created discussion thread.
Licenses: `/issue @user <days>` signs a `NOX1.<payload>.<sig>` Ed25519 token
with `keys/license_private.pem` (gitignored) — the client verifies it fully
offline against the public key embedded in `premium/LicenseManager`.
`/buy` shows accepted coins from the `NOX_WALLETS` env JSON
({"BTC": "...", "LTC": "...", "ETH": "...", "SOL": "..."}).
