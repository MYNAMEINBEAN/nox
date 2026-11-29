"""One-shot server wipe — deletes ALL channels and all deletable roles,
then exits. Run BEFORE provision.py. Usage:
    ./.venv/bin/python wipe.py --yes
"""
import asyncio
import os
import sys

import discord
from dotenv import load_dotenv

load_dotenv()


class Wiper(discord.Client):
    def __init__(self):
        super().__init__(intents=discord.Intents(guilds=True))

    async def on_ready(self):
        gid = int(os.environ["GUILD_ID"])
        guild = self.get_guild(gid)
        if guild is None:
            print(f"! bot is not in guild {gid}")
            await self.close()
            return
        print(f"== wiping {guild.name} ({guild.id})")
        if "--yes" not in sys.argv:
            print("dry run — pass --yes to actually delete:")
            for c in guild.channels:
                print(f"  channel: {c.name}")
            for r in guild.roles:
                print(f"  role: {r.name} managed={r.managed}")
            await self.close()
            return

        # channels first (categories last is automatic — discord allows any order)
        for c in list(guild.channels):
            try:
                await c.delete(reason="nox server rebuild — full wipe")
                print(f"- channel {c.name}")
            except discord.HTTPException as e:
                print(f"! channel {c.name}: {e.text}")
            await asyncio.sleep(0.4)

        me = guild.me
        for r in list(guild.roles):
            if r.is_default() or r.managed:
                continue
            if me and r >= me.top_role:
                print(f"! role {r.name}: above/equal bot top role, skipped")
                continue
            try:
                await r.delete(reason="nox server rebuild — full wipe")
                print(f"- role {r.name}")
            except discord.HTTPException as e:
                print(f"! role {r.name}: {e.text}")
            await asyncio.sleep(0.4)
        print("== wipe done")
        await self.close()


if __name__ == "__main__":
    token = os.environ["DONUT_BOT_TOKEN"]
    Wiper().run(token)
