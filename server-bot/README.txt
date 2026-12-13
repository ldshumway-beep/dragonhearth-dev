DISCORD SERVER BOT
==================

What it does
- Posts a message in your #server-control channel for each game server.
  React with the green check to start the server, or the stop sign to stop it
  (stopping only works when nobody is online).
- When a server has had nobody online for 15 minutes, the bot stops it by itself.
- /modvote add or /modvote remove starts a 24-hour Discord poll about a mod.
- Only people with the "Server Starter" role can start/stop servers or start mod votes.

The bot needs this PC to be on and signed in to Windows. It uses very little memory.
Tip: Settings > Accounts > Sign-in options > "Use my sign-in info to automatically
finish setting up after an update" signs you back in after Windows updates.


ONE-TIME SETUP (about 5 minutes)
--------------------------------
1. Create the bot
   - Go to https://discord.com/developers/applications and click "New Application".
     Name it (for example "Dragonhearth Bot").
   - Open "Bot" on the left. Click "Reset Token", copy the token.
   - Open bot-config.json in this folder with Notepad and paste the token
     between the quotes after "token". Save. Never share this token with anyone.

2. Invite it to your Discord server
   - Open "OAuth2" on the left, then "OAuth2 URL Generator".
   - Tick the scopes "bot" and "applications.commands".
   - Under Bot Permissions tick: View Channels, Send Messages, Manage Messages,
     Read Message History, Add Reactions, Send Polls.
   - Copy the URL at the bottom, open it, pick your Discord server, Authorize.

3. In Discord
   - Make a text channel named  server-control
   - Make a role named  Server Starter  and give it to everyone who may start
     the server (yourself too).
   (Different names? Change "controlChannel" and "starterRole" in bot-config.json.)

4. Start it
   - Double-click "Install autostart.cmd". The bot starts now and every time you
     sign in to Windows. Its control message appears in #server-control.
   - To watch it work instead, use "Start Bot (with window).cmd" (don't run both).
   - To turn it off for good: "Remove autostart.cmd".

If something goes wrong, look at bot.log in this folder.
The Minecraft server's console output (when the bot starts it) goes to
console-dragonhearth.log in this folder.


ADDING ANOTHER SERVER LATER
---------------------------
Add another block to "servers" in bot-config.json (id, name, directory,
startCommand, ports, how to stop it), then restart the bot. It posts a new
control message for that server. Claude can do this for you.
