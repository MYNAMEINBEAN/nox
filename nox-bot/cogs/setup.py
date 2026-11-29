"""/setup — re-apply the NOX server layout (idempotent) from Discord."""
import os

import discord
from discord import app_commands
from discord.ext import commands

import layout

ICON = os.path.join(os.path.dirname(__file__), "..", "assets", "icon.png")


class Setup(commands.Cog):
    def __init__(self, bot):
        self.bot = bot

    @app_commands.command(name="setup",
                          description="create/update the NOX channel layout")
    @app_commands.checks.has_permissions(administrator=True)
    async def setup_cmd(self, it: discord.Interaction):
        await it.response.defer(ephemeral=True)
        lines = await layout.apply(it.guild, log=lambda s: None)
        await layout.seed_welcome(it.guild, ICON)
        await it.followup.send("Layout applied:\n```\n" +
                               ("\n".join(lines) or "up to date") + "\n```")


async def setup(bot):
    await bot.add_cog(Setup(bot))
