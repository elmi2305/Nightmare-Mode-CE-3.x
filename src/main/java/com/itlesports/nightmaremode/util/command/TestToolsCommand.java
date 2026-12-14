package com.itlesports.nightmaremode.util.command;

import btw.community.nightmaremode.NightmareMode;
import com.itlesports.nightmaremode.skill.SkillHandler;
import com.itlesports.nightmaremode.skill.SkillNode;
import com.itlesports.nightmaremode.skill.SkillRegistry;
import com.itlesports.nightmaremode.skill.SkillTreeData;
import net.minecraft.src.ChatMessageComponent;
import net.minecraft.src.CommandBase;
import net.minecraft.src.CommandException;
import net.minecraft.src.EntityPlayerMP;
import net.minecraft.src.ICommandSender;
import net.minecraft.src.WrongUsageException;

public final class TestToolsCommand extends CommandBase {
    public static final String[] NAMES = {
            "testhelp", "testdevmode", "testunlockallskills", "testalwaysshowskillrewards",
            "testfreeskills", "testdisableplayerfatigue", "testfullinventorycapacity", "testclearskills"
    };

    private final String name;

    public TestToolsCommand(String name) {
        this.name = name;
    }

    @Override public String getCommandName() { return name; }
    @Override public String getCommandUsage(ICommandSender sender) {
        return "/" + name + (name.equals("testclearskills") ? " yes imsure" : "");
    }
    @Override public int getRequiredPermissionLevel() { return name.equals("testclearskills") ? 2 : 0; }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return NightmareMode.showBetaOverlay && super.canCommandSenderUseCommand(sender);
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) throws CommandException {
        if (!NightmareMode.showBetaOverlay) throw new CommandException("Tester commands require the beta overlay.");
        if (name.equals("testclearskills")) {
            if (!canCommandSenderUseCommand(sender)) throw new CommandException("commands.generic.permission");
            if (args.length != 2 || !args[0].equals("yes") || !args[1].equals("imsure")) {
                throw new WrongUsageException(getCommandUsage(sender));
            }
            SkillHandler.clearSkillsForTester(getCommandSenderAsPlayer(sender));
            reply(sender, "Cleared your personal skill nodes and all shared world skill nodes. Skill rewards were reset; activity counters were preserved. Other players retain their personal nodes.");
            return;
        }
        if (args.length != 0) throw new WrongUsageException(getCommandUsage(sender));

        switch (name) {
            case "testhelp" -> {
                reply(sender, "Tester commands (available while the beta overlay is enabled):");
                reply(sender, "/testdevmode: toggle developer behavior, including full inventory, debug helpers, and altered mob/world checks.");
                reply(sender, "/testunlockallskills: unlock every skill node for you, including world rewards.");
                reply(sender, "/testclearskills yes imsure: operator-only; clear your personal and shared world nodes, preserving activity counters.");
                reply(sender, "/testalwaysshowskillrewards: toggle hidden skill reward descriptions.");
                reply(sender, "/testfreeskills: toggle unlocking skills by clicking without requirements.");
                reply(sender, "/testdisableplayerfatigue: toggle fatigue suppression.");
                reply(sender, "/testfullinventorycapacity: toggle 9 hotbar and 27 backpack slots.");
                reply(sender, "/testdifficulty [easy|hard], /testcomplexity [low|high]: save world-wide combat/progression settings. Restart required.");
                reply(sender, "Balance overrides: /testeasypollution and /testeasyorequantities require Low progression; /testeasyhungerdrain and /testeasydurability require Easy combat or Low progression. Each toggles baseline behavior and persists in config.");
                reply(sender, "Current: dev mode " + state(NightmareMode.devMode)
                        + ", rewards " + state(NightmareMode.alwaysShowRewards)
                        + ", free skills " + state(NightmareMode.unlockSkillsWithClick)
                        + ", fatigue suppression " + state(NightmareMode.disableFatigue)
                        + ", full inventory " + state(NightmareMode.fullInventoryCapacity) + ".");
                reply(sender, "Dev mode, fatigue suppression, and sandbox creative state are saved in config for dev builds; other session toggles reset on restart.");
            }
            case "testdevmode" -> {
                NightmareMode.devMode = !NightmareMode.devMode;
                NightmareMode.saveDevConfigProperty("DevMode", NightmareMode.devMode);
                reply(sender, "Dev mode: " + state(NightmareMode.devMode)
                        + " (saved in config). Changes inventory capacity, debug helpers, mobs, rituals, and some world checks.");
                reply(sender, "Restart to apply startup-only setup or item visibility; existing terrain stays as generated.");
            }
            case "testunlockallskills" -> {
                EntityPlayerMP player = getCommandSenderAsPlayer(sender);
                SkillHandler.unlockAllSkillsForTester(player);
                SkillTreeData data = player.getData(NightmareMode.SKILL_TREE);
                int unlocked = 0;
                int total = 0;
                for (SkillNode node : SkillRegistry.getNodes()) {
                    total++;
                    if (data.isUnlocked(node)) unlocked++;
                }
                reply(sender, "Your skill nodes: " + unlocked + "/" + total
                        + " unlocked. World skill rewards were also applied where needed and this progress is saved.");
            }
            case "testalwaysshowskillrewards" -> {
                NightmareMode.alwaysShowRewards = !NightmareMode.alwaysShowRewards;
                reply(sender, "Always show skill reward descriptions: " + state(NightmareMode.alwaysShowRewards) + ".");
            }
            case "testfreeskills" -> {
                NightmareMode.unlockSkillsWithClick = !NightmareMode.unlockSkillsWithClick;
                reply(sender, "Unlock skills by clicking without requirements: " + state(NightmareMode.unlockSkillsWithClick)
                        + ". Sandbox restrictions still apply.");
            }
            case "testdisableplayerfatigue" -> {
                NightmareMode.disableFatigue = !NightmareMode.disableFatigue;
                NightmareMode.saveDevConfigProperty("DisablePlayerFatigue", NightmareMode.disableFatigue);
                reply(sender, "Player fatigue suppression: " + state(NightmareMode.disableFatigue) + " (saved in config).");
            }
            case "testfullinventorycapacity" -> {
                NightmareMode.fullInventoryCapacity = !NightmareMode.fullInventoryCapacity;
                reply(sender, "Force full inventory capacity: " + state(NightmareMode.fullInventoryCapacity)
                        + " (9 hotbar, 27 backpack slots when on). Dev mode or creative may also grant full capacity.");
            }
            default -> throw new WrongUsageException(getCommandUsage(sender));
        }
    }

    private static String state(boolean value) {
        return value ? "ON" : "OFF";
    }

    private static void reply(ICommandSender sender, String message) {
        sender.sendChatToPlayer(ChatMessageComponent.createFromText(message));
    }
}
