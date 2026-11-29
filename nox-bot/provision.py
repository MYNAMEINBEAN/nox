"""One-shot server provision — applies the NOX layout to the live guild
via the bot token, then exits. Usage:

    ./.venv/bin/python provision.py          # create/update layout
    ./.venv/bin/python provision.py --prune  # also DELETE channels not in
                                             # the layout (prints them first;
                                             # requires --yes to confirm)
"""
import asyncio
import os
import sys

import discord
from dotenv import load_dotenv

import layout

load_dotenv()


class Provisioner(discord.Client):
    def __init__(self, prune: bool):
        super().__init__(intents=discord.Intents(guilds=True))
        self.prune = prune

    async def on_ready(self):
        gid = int(os.environ["GUILD_ID"])
        guild = self.get_guild(gid)
        if guild is None:
            print(f"! bot is not in guild {gid}")
            await self.close()
            return
        print(f"== provisioning {guild.name} ({guild.id})")
        await layout.apply(guild)
        await layout.seed_welcome(
            guild, os.path.join(os.path.dirname(__file__),
                                "assets", "icon.png"))

        if self.prune:
            keep = {c for _, _, chans in layout.LAYOUT for c, _, _ in chans}
            keep |= {v for v, _ in layout.VOICE_CHANNELS}
            keep |= set(layout.RENAME)          # legacy names awaiting migration
            cats = {n for n, _, _ in layout.LAYOUT}
            stray = [c for c in guild.channels
                     if c.name not in keep
                     and (c.category is None or c.category.name not in cats)
                     or (isinstance(c, discord.CategoryChannel)
                         and c.name not in cats)]
            # don't delete j2c-spawned voice channels — they self-clean
            stray = [c for c in stray
                     if not (isinstance(c, discord.VoiceChannel)
                             and c.name.startswith(layout.VC_PREFIX))]
            if "--yes" in sys.argv:
                for c in stray:
                    try:
                        await c.delete(reason="nox provision --prune")
                        print(f"- deleted {c.name}")
                    except discord.HTTPException as e:
                        print(f"! could not delete {c.name}: {e.text}")
            else:
                print("\nstray channels (re-run with --prune --yes to delete):")
                for c in stray:
                    print(f"  - {c.name} ({type(c).__name__})")
        await self.close()


if __name__ == "__main__":
    token = os.environ["DONUT_BOT_TOKEN"]
    Provisioner(prune="--prune" in sys.argv).run(token)
