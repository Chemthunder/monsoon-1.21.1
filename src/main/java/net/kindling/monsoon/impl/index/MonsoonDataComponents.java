package net.kindling.monsoon.impl.index;

import com.mojang.serialization.Codec;
import net.acoyt.acornlib.api.registrants.DataComponentTypeRegistrant;
import net.kindling.monsoon.impl.Monsoon;
import net.minecraft.component.ComponentType;
import net.minecraft.network.codec.PacketCodecs;

public interface MonsoonDataComponents {
    DataComponentTypeRegistrant COMPONENT_TYPES = new DataComponentTypeRegistrant(Monsoon.MOD_ID);

    ComponentType<Boolean> REPAIRED = COMPONENT_TYPES.register("repaired", Codec.BOOL, PacketCodecs.BOOL);

    static void init() {
        //
    }
}
