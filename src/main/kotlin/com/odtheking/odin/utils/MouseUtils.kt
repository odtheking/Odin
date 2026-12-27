package com.odtheking.odin.utils

import com.odtheking.odin.OdinMod.mc

fun mouseX() = (mc.mouseHandler.getScaledXPos(mc.window)).toInt()
fun mouseY() = (mc.mouseHandler.getScaledYPos(mc.window)).toInt()
