"""Clip sharing: posts with media or links in #clips / #finds get a ⭐ vote
reaction and an auto-created discussion thread so the channel stays clean.
"""
import re

import discord
from discord.ext import commands

import layout

LINK = re.compile(r"https?://\S+", re.I)


class Clips(commands.Cog):
    def __init__(self, bot):
        self.bot = bot

    @commands.Cog.listener()
    async def on_message(self, m: discord.Message):
        if (m.author.bot or not m.guild or not m.channel.name
                or m.channel.name not in layout.CLIP_CHANNELS):
            return
        if not m.attachments and not LINK.search(m.content):
            return
        try:
            await m.add_reaction("⭐")
        except discord.HTTPException:
            pass
        title = (m.content.splitlines()[0][:60] or "clip").strip() or "clip"
        try:
            await m.create_thread(
                name=f"💬 {m.author.display_name} — {title}"[:100])
        except discord.HTTPException:
            pass


async def setup(bot):
    await bot.add_cog(Clips(bot))
