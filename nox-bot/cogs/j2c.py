"""Join-to-Create voice: members join the '＋ create vc' lobby, get moved into
a personal '・<name>' channel they fully control, channel self-destructs when
empty. /vc gives owners rename/limit/lock/unlock/kick controls.
"""
import discord
from discord import app_commands
from discord.ext import commands

import layout


class J2C(commands.Cog):
    def __init__(self, bot):
        self.bot = bot
        self.owners: dict[int, int] = {}   # channel_id -> owner member_id

    @commands.Cog.listener()
    async def on_voice_state_update(self, member: discord.Member,
                                    before: discord.VoiceState,
                                    after: discord.VoiceState):
        # join lobby -> spawn personal vc
        if (after.channel and after.channel.name == layout.J2C_LOBBY
                and after.channel != before.channel):
            cat = after.channel.category
            vc = await after.channel.guild.create_voice_channel(
                f"{layout.VC_PREFIX}{member.display_name}"[:32], category=cat,
                overwrites={
                    after.channel.guild.default_role:
                        discord.PermissionOverwrite(view_channel=True),
                    member: layout.OWNER_PERMS},
                reason=f"j2c for {member}")
            self.owners[vc.id] = member.id
            await member.move_to(vc)

        # empty spawned channel -> delete; owner left non-empty -> transfer
        ch = before.channel
        if (ch and ch.id in self.owners and ch != after.channel):
            if not ch.members:
                del self.owners[ch.id]
                await ch.delete(reason="j2c empty")
            elif self.owners.get(ch.id) == member.id:
                nxt = ch.members[0]
                self.owners[ch.id] = nxt.id
                await ch.set_permissions(nxt, overwrite=layout.OWNER_PERMS)

    # stale channels after a bot restart are recognised by the VC_PREFIX
    async def _owned(self, it: discord.Interaction) -> discord.VoiceChannel | None:
        ch = it.user.voice.channel if it.user.voice else None
        if ch is None or not ch.name.startswith(layout.VC_PREFIX):
            await it.response.send_message(
                f"join your own vc first ({layout.J2C_LOBBY})", ephemeral=True)
            return None
        if self.owners.get(ch.id) in (None, it.user.id):
            self.owners[ch.id] = it.user.id
            return ch
        await it.response.send_message("you don't own this vc", ephemeral=True)
        return None

    vc = app_commands.Group(name="vc", description="control your voice channel")

    @vc.command(name="rename", description="rename your vc")
    async def rename(self, it: discord.Interaction, name: str):
        ch = await self._owned(it)
        if ch:
            await ch.edit(name=f"{layout.VC_PREFIX}{name}"[:32])
            await it.response.send_message(
                f"renamed → {layout.VC_PREFIX}{name}", ephemeral=True)

    @vc.command(name="limit", description="user limit (0 = open)")
    async def limit(self, it: discord.Interaction, n: app_commands.Range[int, 0, 99]):
        ch = await self._owned(it)
        if ch:
            await ch.edit(user_limit=n)
            await it.response.send_message(
                f"limit → {'open' if n == 0 else n}", ephemeral=True)

    @vc.command(name="lock", description="lock your vc (no one can join)")
    async def lock(self, it: discord.Interaction):
        ch = await self._owned(it)
        if ch:
            await ch.set_permissions(it.guild.default_role, connect=False)
            await it.response.send_message("locked", ephemeral=True)

    @vc.command(name="unlock", description="unlock your vc")
    async def unlock(self, it: discord.Interaction):
        ch = await self._owned(it)
        if ch:
            await ch.set_permissions(it.guild.default_role, connect=None)
            await it.response.send_message("unlocked", ephemeral=True)

    @vc.command(name="kick", description="kick a member from your vc")
    async def kick(self, it: discord.Interaction, member: discord.Member):
        ch = await self._owned(it)
        if ch:
            if member in ch.members:
                await member.move_to(None)
                await it.response.send_message(f"kicked {member.mention}",
                                               ephemeral=True)
            else:
                await it.response.send_message("not in your vc", ephemeral=True)


async def setup(bot):
    await bot.add_cog(J2C(bot))
