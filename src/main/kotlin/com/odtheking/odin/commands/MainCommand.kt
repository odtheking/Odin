package com.odtheking.odin.commands

import com.github.stivais.commodore.Commodore
import com.github.stivais.commodore.parsers.CommandParsable
import com.github.stivais.commodore.utils.GreedyString
import com.github.stivais.commodore.utils.SyntaxException
import com.odtheking.odin.OdinMod
import com.odtheking.odin.OdinMod.mc
import com.odtheking.odin.clickgui.HudManager
import com.odtheking.odin.features.ModuleManager
import com.odtheking.odin.features.impl.render.ClickGUIModule
import com.odtheking.odin.utils.*
import com.odtheking.odin.utils.skyblock.PartyUtils
import com.odtheking.odin.utils.skyblock.dungeon.DungeonUtils

val mainCommand = Commodore("odin", "od") {
    runs {
        mc.schedule { mc.setScreenAndShow(OdinMod.clickGUI) }
    }

    literal("edithud").runs {
        mc.schedule { mc.setScreenAndShow(HudManager) }
    }

    literal("tps").runs {
        modMessage(ServerUtils.getTpsString())
    }

    literal("ping").runs {
        modMessage("§aPing: §f${ServerUtils.averagePing}ms")
    }

    literal("ep").runs { amount: Int? ->
        fillItemFromSack(amount?: 16, "ENDER_PEARL", "ender_pearl", true)
    }

    literal("ij").runs { amount: Int? ->
        fillItemFromSack(amount?: 64, "INFLATABLE_JERRY", "inflatable_jerry", true)
    }

    literal("sl").runs { amount: Int? ->
        fillItemFromSack(amount?: 16, "SPIRIT_LEAP", "spirit_leap", true)
    }

    literal("sb").runs { amount: Int? ->
        fillItemFromSack(amount?: 64, "SUPERBOOM_TNT", "superboom_tnt", true)
    }

    literal("dd").runs { amount: Int? ->
        fillItemFromSack(amount?: 64, "DUNGEON_DECOY", "dungeon_decoy", true)
    }

    literal("tap").runs { amount: Int? ->
        fillItemFromSack(amount?: 64, "TOXIC_ARROW_POISON", "toxic_arrow_poison", true)
    }

    literal("twap").runs { amount: Int? ->
        fillItemFromSack(amount?: 64, "TWILIGHT_ARROW_POISON", "twilight_arrow_poison", true)
    }

    literal("sendcoords").runs { message: GreedyString? ->
        sendChatMessage(getPositionString() + if (message == null) "" else " ${message.string}")
    }

    literal("leaporder").executable {
        param("member1").suggests { PartyUtils.members.map { it.lowercase() } }
        param("member2").suggests { PartyUtils.members.map { it.lowercase() } }
        param("member3").suggests { PartyUtils.members.map { it.lowercase() } }
        param("member4").suggests { PartyUtils.members.map { it.lowercase() } }

        runs { member1: String?, member2: String?, member3: String?, member4: String? ->
            val players = listOf(member1, member2, member3, member4).mapNotNull { it?.lowercase() }
            DungeonUtils.customLeapOrder = players
            modMessage("§aCustom leap order set to: §f${member1}, ${member2}, ${member3}, $member4")
        }
    }

    literal("paul") {
        runs {
            val type=when(DungeonUtils.paulOverride){
                true -> "§fon"
                false -> "§foff"
                null -> "§fauto"
            }
            modMessage("§aPaul bonus is currently ${type}§a.")
        }
        literal("auto").runs {
            DungeonUtils.paulOverride = null
            modMessage("§aPaul bonus set to §fauto§a.")
        }
        literal("on").runs {
            DungeonUtils.paulOverride = true
            modMessage("§aPaul bonus forced §fon§a.")
        }
        literal("off").runs {
            DungeonUtils.paulOverride = false
            modMessage("§aPaul bonus forced §foff§a.")
        }
    }

    literal("toggle") {
        literal("module").executable {
            param("moduleName") {
                suggests { ModuleManager.modules.keys.map { it.replace(" ", "_") } }
            }

            runs { moduleName: String ->
                val module = ModuleManager.modules[moduleName.replace("_", " ")] ?: throw SyntaxException("Module not found.")
                module.toggle()
                module.config?.save()
                modMessage("§aModule §f${module.name} §ahas been ${if (module.enabled) "enabled" else "disabled"}.")
            }
        }
    }

    literal("reset") {
        literal("module").executable {
            param("moduleName") {
                suggests { ModuleManager.modules.keys.map { it.replace(" ", "_") } }
            }

            runs { moduleName: String ->
                val module = ModuleManager.modules[moduleName.replace("_", " ")]
                    ?: throw SyntaxException("Module not found.")

                module.settings.forEach { (_, setting) -> setting.reset() }
                module.config?.save()
                modMessage("§aSettings for module §f${module.name} §ahas been reset to default values.")
            }
        }

        literal("clickgui").runs {
            ClickGUIModule.resetPositions()
            modMessage("Reset click gui positions.")
        }
        literal("hud").runs {
            HudManager.resetHUDS()
            modMessage("Reset HUD positions.")
        }
    }

    runs { floor: Floors -> sendCommand("joininstance ${floor.instance()}") }
    runs { tier: KuudraTier -> sendCommand("joininstance ${tier.instance()}") }
}

@CommandParsable
private enum class Floors {
    F1, F2, F3, F4, F5, F6, F7, M1, M2, M3, M4, M5, M6, M7;

    private val floors = listOf("one", "two", "three", "four", "five", "six", "seven")
    fun instance() = "${if (ordinal > 6) "master_" else ""}catacombs_floor_${floors[(ordinal % 7)]}"
}

@CommandParsable
private enum class KuudraTier(private val test: String) {
    T1("normal"), T2("hot"), T3("burning"), T4("fiery"), T5("infernal");

    fun instance() = "kuudra_${test}"
}
