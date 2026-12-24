package net.tiew.operationWild.screen.manuscript;

import net.minecraft.network.chat.Component;

record OWManuscriptMark(OWManuscriptIcon icon, Component label, boolean selected, boolean alert, Runnable open) {
}
