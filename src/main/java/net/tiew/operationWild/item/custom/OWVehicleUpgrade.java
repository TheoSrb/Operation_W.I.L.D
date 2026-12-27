package net.tiew.operationWild.item.custom;

import net.minecraft.network.chat.MutableComponent;

import java.util.List;

public interface OWVehicleUpgrade {

    List<String> vehicles();

    List<MutableComponent> effects();
}
